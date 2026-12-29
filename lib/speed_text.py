"""P07 / ARMv7. Add a single JNI input and a component-owned delayed text refresh.
No executable memory writes at runtime. Keep the HSL, observer and setter value paths intact.
"""
from hashlib import sha256
from io import BytesIO
from struct import pack, pack_into, unpack_from
from capstone import Cs, CS_ARCH_ARM, CS_MODE_THUMB
from keystone import Ks, KS_ARCH_ARM, KS_MODE_THUMB
from elftools.elf.elffile import ELFFile

SO = "lib/armeabi-v7a/libautonavi.so"
ORIGINAL = "63045202bc0e9ce2e1ecb0ecd6fe231c5f5248e1db8247157a2e014d86f05450"
JNI = "Java_DcySpeed_publish"
RX = 0x6bb0f0
STATE = 0x71b478  # first new byte of BSS, 8-byte aligned; no UI pointers
QUEUE = RX
CHECK = RX+0x140
PUBLISH = RX+0x200
READ = PUBLISH+0x90
SELECT = READ+0x90
PREPARE = SELECT+0x60
FORMAT = PREPARE+0x10
INIT = FORMAT+0x34
TICK = INIT+0x20
POST = TICK+0x70
DELAY = 250
TTL = 2500
ks = Ks(KS_ARCH_ARM,KS_MODE_THUMB)
cs = Cs(CS_ARCH_ARM,CS_MODE_THUMB)

def asm(s,addr):
    data,_ = ks.asm(s,addr)
    assert data
    return bytes(data)

def elfhash(name):
    h=0
    for c in name.encode():
        h=(h<<4)+c
        x=h&0xf0000000
        h=(h^(x>>24))&~x
    return h

def gnuhash(name):
    h=5381
    for c in name.encode():
        h=(h*33+c)&0xffffffff
    return h

def add_export(data,buf,length):
    """Keep all old symbol indices/strings, relocation offsets, segments and dependencies.
    Make room for one dynsym and its name inside the old table area by using fewer
    SysV hash buckets. The unused padding after versym fits the extra halfword.
    """
    elf=ELFFile(BytesIO(data))
    symbols=list(elf.get_section_by_name('.dynsym').iter_symbols())
    n=len(symbols)
    assert n==4249 and elf['e_shentsize']==40 and elf['e_shnum']==28
    def header(i,addr,length):
        p=elf['e_shoff']+i*40
        pack_into('<III',buf,p+12,addr,addr,length)
    strings=elf.get_section_by_name('.dynstr').data()
    start=0x10b80
    assert data[start:start+len(strings)]==strings and strings.endswith(b'\0')
    pack_into('<IIIBBH',buf,start,len(strings),PUBLISH|1,length,0x12,0,13)
    header(3,0x1f0,(n+1)*16)
    start+=16
    strings+=JNI.encode()+b'\0'
    buf[start:start+len(strings)]=strings
    header(4,start,len(strings))
    g=(start+len(strings)+3)&~3
    buf[start+len(strings):g]=bytes(g-start-len(strings))
    gnu=bytearray(elf.get_section_by_name('.gnu.hash').data())
    buckets,first,words,shift=unpack_from('<4I',gnu)
    assert (buckets,first,words,shift)==(1031,3151,256,13)
    h=gnuhash(JNI)
    b=16+4*words+4*(h%buckets)
    assert unpack_from('<I',gnu,b)==(0,) and len(gnu)==16+4*(words+buckets+n-first)
    pack_into('<I',gnu,b,n)
    w=16+4*((h//32)%words)
    bloom=unpack_from('<I',gnu,w)[0] | 1<<(h%32) | 1<<((h>>shift)%32)
    pack_into('<I',gnu,w,bloom)
    gnu+=pack('<I',h|1)
    buf[g:g+len(gnu)]=gnu
    header(5,g,len(gnu))
    sysv=g+len(gnu)
    nb=(0x4f12c-sysv)//4-2-(n+1)
    table=[0]*nb
    chains=[0]*(n+1)
    for i,name in enumerate([s.name for s in symbols]+[JNI]):
        if not i:continue
        k=elfhash(name)%nb
        chains[i],table[k]=table[k],i
    buf[sysv:0x4f12c]=pack('<'+'I'*(2+nb+n+1),nb,n+1,*table,*chains)
    header(6,sysv,0x4f12c-sysv)
    header(7,0x4f12c,2*(n+1))
    assert buf[0x5125e:0x51260]==b'\0\0'
    pack_into('<H',buf,0x5125e,1)
    updates={'DT_HASH':sysv,'DT_GNU_HASH':g,'DT_STRTAB':start,'DT_STRSZ':len(strings)}
    dyn=elf.get_section_by_name('.dynamic')
    for i,tag in enumerate(dyn.iter_tags()):
        if tag.entry.d_tag in updates:
            pack_into('<I',buf,dyn['sh_offset']+8*i+4,updates.pop(tag.entry.d_tag))
    assert not updates
    # Expand the writable zero-fill by 16 bytes, retaining the same mapped pages.
    assert unpack_from('<I',buf,0x88)==(0x5eeec,)
    pack_into('<I',buf,0x88,0x5eeec+16)
    pack_into('<I',buf,elf['e_shoff']+23*40+20,0x9450+16)

def queue(data):
    """Specialize this exact component's runOnUIThread<int> for the new tick.
    Reuse the library's callable ABI, destructor and tracked CGAsyncObject jobs.
    No changes to the existing integer callback or any other component.
    """
    src=0x1e720c
    end=0x1e7342
    delta=QUEUE-src
    out=bytearray(0x200)
    out[:end-src]=data[src:end]
    def setat(pc,s,size):
        code=asm(s,pc+delta)
        assert len(code)==size,(hex(pc),code.hex())
        out[pc-src:pc-src+size]=code
    # All calls are outside the copied range. Local branches retain their offsets.
    calls=0
    for ins in cs.disasm(data[src:end],src):
        if ins.mnemonic in ('bl','blx'):
            setat(ins.address,ins.mnemonic+' '+ins.op_str,4)
            calls+=1
    assert calls==12,calls
    setat(end,'b.w #0x1e7342',4)
    for literal,addpc,original in [(0x1e73d8,0x1e721c,0x70e188),(0x1e73f4,0x1e7252,0x6d2f84),
        (0x1e73f8,0x1e727e,0x6d2f30),(0x1e73fc,0x1e729c,0x1e7175),
        (0x1e7400,0x1e729e,0x6d2f4c),(0x1e7404,0x1e7320,0x1e7175)]:
        assert unpack_from('<i',data,literal)[0]+addpc+4==original
        target=TICK|1 if original==0x1e7175 else original
        pack_into('<i',out,literal-src,target-addpc-4-delta)
    # Stack args: 64-bit delay, policy=0, priority=2, original source metadata layout.
    setat(0x1e7304,f'''
        movs r0, #{DELAY}
        movs r1, #0
        strd r0,r1,[sp]
        movs r0, #2
        strd r1,r0,[sp,#8]
        mov r2,sl
        ldr r0,[r7,#8]
        strd r0,r1,[sp,#16]
    ''',0x16)
    return bytes(out)

def state(register,pc):
    # A PC-relative BSS address; start of each sequence is known and word-aligned.
    diff=STATE-pc-12
    return f'movw {register},#{diff&65535}; movt {register},#{diff>>16}; add {register},pc'

def build(data):
    assert __debug__ and sha256(data).hexdigest()==ORIGINAL
    buf=bytearray(data)
    assert not any(data[RX:0x6bb58c])
    blocks={}
    def code(addr,limit,name,s):
        block=asm(s,addr)
        assert addr+len(block)<=limit,(name,len(block),limit-addr)
        buf[addr:addr+len(block)]=block
        blocks[name]=(addr,len(block))
        return len(block)
    buf[QUEUE:PUBLISH]=queue(data)
    # The original invalid -> invalid comparison normally skips repaint even
    # if the car accelerated. Request one only when the text actually changed.
    # Keep fp (the original value stored by the setter) and all flags upstream.
    code(CHECK,QUEUE+0x1cc,"same_value",f'''
        push {{r4,lr}}
        nop
        {state("r4",CHECK+4)}
        ldr.w r0,[r8,#0x148]
        cmp r0,fp
        bne same_done
        ldr r1,[r4,#8]
        cbz r1,same_done
        ldr r1,[sp,#0x3c]
        ldr r2,[sp,#0x40]
        orrs r1,r2
        bne same_done
        bl #{READ}
        cmn.w r0,#2
        beq unchanged
        ldr r1,[sp,#0x38]
        cmp r1,#1
        it ne
        movne.w r0,#-1
        ldr r1,[r4,#12]
        ubfx r1,r1,#0,#10
        subs r1,#2
        cmp r0,r1
        beq unchanged
        mvn.w r0,fp
        b same_done
    unchanged:
        mov r0,fp
    same_done:
        pop {{r4,pc}}
    ''')
    # JNI jint publish(jint sampleSec, jint (sampleMs<<10 | (kph+2))).
    # libGPlatformInterface I_LibGetFunc takes UTF-16; Android ARM32 RTLD_DEFAULT = -1.
    # Clock is Android elapsedRealtime's CLOCK_BOOTTIME, including suspend.
    size=code(PUBLISH,READ,"publish",f'''
        push {{r4,r5,r6,lr}}
        nop
        {state("r4",PUBLISH+4)}
        mov r5,r2
        mov r6,r3
        ldr r0,[r4,#8]
        cmp r0,#0
        bne store
        mov.w r0,#-1
        adr r1,clockname
        blx #0xf07d4
        cmp r0,#0
        beq unavailable
        str r0,[r4,#8]
    store:
        dmb ish
    again:
        ldrexd r0,r1,[r4]
        strexd r2,r5,r6,[r4]
        cmp r2,#0
        bne again
        dmb ish
        ldr r0,[r4,#12]
        pop {{r4,r5,r6,pc}}
    unavailable:
        mov.w r0,#-1
        pop {{r4,r5,r6,pc}}
        .align 2
    clockname:
        .short 99,108,111,99,107,95,103,101,116,116,105,109,101,0
    ''')
    add_export(data,buf,size)
    # Return -2 for no producer (stock), -1 for missing/stale data, otherwise km/h.
    code(READ,SELECT,"freshness",f'''
        push {{r4,r5,r6,lr}}
        sub sp,#8
        {state("r4",READ+4)}
        ldrexd r2,r3,[r4]
        clrex
        dmb ish
        cmp r3,#0
        beq stock
        mov r5,r2
        mov r6,r3
        ldr r2,[r4,#8]
        cmp r2,#0
        beq stock
        movs r0,#7
        mov r1,sp
        blx r2
        cmp r0,#0
        bne expired
        ldrd r0,r1,[sp]
        subs r0,r0,r5
        cmp r0,#3
        bhi expired
        movw r2,#1000
        muls r0,r2,r0
        movw r3,#0xde83
        movt r3,#0x431b
        umull r2,r3,r1,r3
        add.w r0,r0,r3,lsr #18
        sub.w r0,r0,r6,lsr #10
        movw r1,#{TTL}
        cmp r0,r1
        bhs expired
        ubfx r0,r6,#0,#10
        subs r0,#2
        b done
    stock:
        mvn.w r0,#1
        b done
    expired:
        mov.w r0,#-1
    done:
        add sp,#8
        pop {{r4,r5,r6,pc}}
    ''')
    # LocInfo: use only ordinary, usable, non-simulation main cache. Original
    # navigation, simulated routes and all other widgets keep their own members.
    code(SELECT,PREPARE,"select",f'''
        push {{r4,r5,r6,lr}}
        mov r4,r0
        bl #{READ}
        cmn.w r0,#2
        beq original
        mov r5,r0
        blx #0xedbe8
        cmp r0,#0
        beq missing
        mov r6,r0
        sub.w sp,sp,#0x500
        mov r0,sp
        bl #0x18df38
        mov r0,r6
        mov r1,sp
        blx #0xedee8
        ldr r0,[sp,#4]
        ldr r1,[sp,#8]
        orrs r0,r1
        bne simulated
        ldr r0,[sp]
        cmp r0,#1
        beq finish
        mov.w r5,#-1
        b finish
    simulated:
        ldr.w r5,[r4,#0x148]
    finish:
        mov r0,sp
        bl #0x18e0b4
        add.w sp,sp,#0x500
        mov r0,r5
        pop {{r4,r5,r6,pc}}
    missing:
        mov.w r0,#-1
        pop {{r4,r5,r6,pc}}
    original:
        ldr.w r0,[r4,#0x148]
        pop {{r4,r5,r6,pc}}
    ''')
    # Slot 0x34 is scratch until Int32ToString16 constructs its return object.
    code(PREPARE,FORMAT,"prepare",f'''
        push {{r4,lr}}
        mov r0,r4
        bl #{SELECT}
        str r0,[sp,#0x3c]
        ldr.w r0,[r4,#0x144]
        pop {{r4,pc}}
    ''')
    code(FORMAT,INIT,"format",f'''
        {state("r2",FORMAT)}
        ldr.w r8,[r4,#0x144]
        ldr r1,[sp,#0x34]
        ldr r0,[r2,#12]
        lsrs r0,#10
        adds r0,#1
        ubfx r0,r0,#0,#21
        adds r3,r1,#2
        orr.w r0,r3,r0,lsl #10
        str r0,[r2,#12]
        bx lr
    ''')
    # InitInnerOnce runs once per component. Its own asynchronous queue holds
    # the callback, and stops accepting work on component teardown.
    code(INIT,TICK,"init",f'''
        push {{r4,lr}}
        mov r4,r0
        bl #0x1e6a24
        mov r0,r4
        bl #{SELECT}
        mov r1,r0
        mov r0,r4
        pop.w {{r4,lr}}
        b.w #{POST}
    ''')
    # Compare against the last formatter too: a callback can paint a number
    # between two timer firings that both observe "--" (e.g. across sleep).
    code(TICK,POST,"tick",f'''
        push {{r4,r5,r6,lr}}
        mov r4,r0
        {state("r6",TICK+4)}
        mov r5,r1
        ldrb.w r0,[r4,#0x140]
        cbz r0,stop
        ldr.w r0,[r4,#0x144]
        cbz r0,stop
        blx #0xedd74
        sub.w r0,r0,r5,lsr #10
        ubfx r0,r0,#0,#22
        cmp r0,#100
        blo stop
        ubfx r5,r5,#0,#10
        subs r5,#2
        mov r0,r4
        bl #{SELECT}
        ldr r2,[r6,#12]
        mov r6,r0
        cmp r0,r5
        bne redraw
        ubfx r2,r2,#0,#10
        subs r2,#2
        cmp r0,r2
        beq repost
    redraw:
        mov r0,r4
        movs r1,#0
        bl #0x1e6a24
    repost:
        mov r0,r4
        mov r1,r6
        bl #{POST}
    stop:
        pop {{r4,r5,r6,pc}}
    ''')
    size=code(POST,0x6bb58c,"post",f'''
        push {{r4,r5,r6,lr}}
        sub sp,#24
        mov r4,r0
        adds r5,r1,#2
        blx #0xedd74
        mov r2,r4
        orr.w r3,r5,r0,lsl #10
        adr r0,sourcefile
        str r0,[sp]
        movs r0,#0
        str r0,[sp,#4]
        add r4,sp,#8
        mov r0,r4
        add.w r1,r2,#0x44
        bl #{QUEUE}
        mov r0,r4
        bl #0xf92dc
        add sp,#24
        pop {{r4,r5,r6,pc}}
        .align 2
    sourcefile:
        .byte 68,99,121,83,112,101,101,100,0
    ''')
    end=POST+size
    assert unpack_from('<II',data,0x64)==(RX,RX)
    pack_into('<II',buf,0x64,end,end)
    for pc,old,op in [(0x1e69c4,'d8f84801',f'bl #{CHECK}'),
                      (0x1e6ace,'d4f84401',f'bl #{PREPARE}'),(0x1e6b98,'d4e95181',f'bl #{FORMAT}'),
                      (0x1e6caa,'d4f84801','ldr.w r0,[sp,#0x34]'),(0x1e8bb2,'fdf737ff',f'bl #{INIT}')]:
        assert data[pc:pc+4].hex()==old
        code(pc,pc+4,hex(pc),op)
    assert len(data)==len(buf)
    return bytes(buf),blocks
