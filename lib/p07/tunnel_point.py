"""DCY11 A only. Apply after recovery_point.build. No APK or runtime inputs.

One active Guide. Stage 0: none; 1: just selected, pending camera callback;
2: A selection; 3: A location confirmed in tunnel; 4: first V; 5: low seen.
The point key is compared on native selection only. No speed or decision cache.
"""
from hashlib import sha256
from struct import pack_into, unpack_from
from io import BytesIO
from . import recovery_point as base

FIX2 = 'cb1f5cb1f5a732fc0f4083b24a4af45aea31904ab2816a7e1560feff1bee61a1'
START = 0x6fdd34
STATE = base.SEEN + 4
SPACE = 32
check = base.require


def fragments():
    from capstone import Cs, CS_ARCH_ARM, CS_MODE_THUMB
    from keystone import Ks, KS_ARCH_ARM, KS_MODE_THUMB

    ks = Ks(KS_ARCH_ARM, KS_MODE_THUMB)
    cs = Cs(CS_ARCH_ARM, CS_MODE_THUMB)
    buf = bytearray()
    changes = {}
    def pc():
        return START + len(buf)
    def asm(text, at):
        return bytes(ks.asm(text, at)[0])
    def emit(text):
        buf.extend(asm(text, pc()))
    def jump(site, dest, op='b.w'):
        data = asm(f'{op} #{dest}', site)
        i, = cs.disasm(data, site)
        check(len(data)==4 and i.mnemonic==op and i.op_str==f'#{dest:#x}', 'branch')
        return data
    def address(reg):
        d = STATE - pc() - 12
        emit(f'movw {reg},#{d & 65535}; movt {reg},#{d >> 16}; add {reg},pc')

    # Route change, replace, stop, reset-camera and actual path-ID store.
    # LR has been saved by each prologue. Keep all argument registers intact.
    for site,expected,original in (
        ((0x3b9664,0x3b00a4,0x3b8204,0x3ab6f8),'2de9000f','push.w {r8-r11}'),
        ((0x3f4c68,),'4df8048d','str r8,[sp,#-4]!'),
        ((0x3f52e6,),'c8f80451','str r5,[r8,#0x104]')):
        for addr in site:
            changes[addr]=(expected,jump(addr,pc(),'bl'))
        check(asm(original,pc()).hex()==expected,'lifecycle instruction')
        emit(original)
        emit('push {r0,r1}')
        address('r1')
        emit('movs r0,#0; str r0,[r1]; dmb ish; pop {r0,r1}; bx lr')

    # r6 is the selected item and r6->sub is still owned by this callback.
    # Equality only: Guide instance, nonzero main/sub IDs and selected limit.
    # Only the native store below supplies the limit used by the stock judge.
    changes[0x3b7f8e]=('c4f8fc02',jump(0x3b7f8e,pc(),'bl'))
    emit('str.w r0,[r4,#0x2fc]; push {r4-r7,lr}')
    address('r5')
    emit("""
        ldr r1,[r6,#0x30]
        ldrd r2,r3,[r6]
        ldrd r6,r7,[r1]
        orrs.w ip,r2,r3
        beq invalid
        orrs.w ip,r6,r7
        beq invalid
        ldr r1,[r5]
        cmp r1,#2
        blo changed
        ldr r1,[r5,#4]
        cmp r1,r4
        bne changed
        ldr r1,[r5,#8]
        cmp r1,r2
        bne changed
        ldr r1,[r5,#12]
        cmp r1,r3
        bne changed
        ldr r1,[r5,#16]
        cmp r1,r6
        bne changed
        ldr r1,[r5,#20]
        cmp r1,r7
        bne changed
        ldr r1,[r5,#24]
        cmp r1,r0
        beq done
    changed:
        movs r1,#1
        str r1,[r5]
        str r4,[r5,#4]
        strd r2,r3,[r5,#8]
        strd r6,r7,[r5,#16]
        str r0,[r5,#24]
        b done
    invalid:
        movs r1,#0
        str r1,[r5]
    done:
        pop {r4-r7,pc}
    """)
    # Carry bit 1 = approved camera grade 2, bit 2 = its original full request.
    # Native 3c09c6 sets both before the interval OR. Interval alone or a
    # level-1 camera cannot enter ready. Keep the native display setter/permit.
    changes[0x3c0a60]=('4ff000094ff00008',asm('and.w r8,r9,#2; ubfx r9,r9,#2,#1',0x3c0a60))
    changes[base.SITE]=('3df3ddb8',jump(base.SITE,pc()))
    emit('push.w {r0,r5,r6,r7,r10,lr}; sub sp,#176')
    address('r5')
    # Return addresses are relative to the library's load bias.
    anchor=pc()+4
    emit('mov r7,pc')
    def relative(ret):
        d=anchor-ret
        return f'movw r2,#{d&65535}; movt r2,#{d>>16}; cmp r1,r2'
    # [sp+172] is beyond the getter's 0xac bytes in the 176-byte local area.
    # Preserve the native full request for this call only. Recovery remains
    # entirely with fix2, including its handling of an already-open point.
    emit(f"""
        str r9,[sp,#172]
        ldrb r6,[r0,#0x754]
        cmp r6,#0
        it eq
        moveq.w r9,#0
        ldr r1,[r5]
        cmp r1,#0
        beq finish
        ldr r2,[r5,#4]
        cmp r2,r4
        bne cancel
        ldr r2,[r4,#0x2fc]
        subs r3,r2,#1
        cmp r3,#253
        bhi cancel
        ldr r3,[r5,#24]
        cmp r2,r3
        bne cancel
        ldr r2,[r0,#0x760]
        cmp r2,#2
        bne cancel
        ldr r2,[r4,#0x1a4]
        cmp r2,#0
        bne cancel
        cmp r1,#4
        blo caller
        cmp r6,#0
        beq caller
        ldr r2,[r0,#20]
        uxtb r2,r2
        cmp r2,#65
        beq cancel
    caller:
        ldr r1,[sp,#{200+0x624}]
        subs r1,r7,r1
        {relative(0x3bf1e9)}
        beq location
        {relative(0x3b7fed)}
        bne finish
        ldr r1,[r5]
        cmp r1,#1
        bne finish
        cmp r6,#1
        bne cancel
        ldrh r1,[r0,#20]
        cmp r1,#65
        bne cancel
        str r0,[r5,#28]
        movs r1,#2
        str r1,[r5]
        b finish
    location:
        ldr r1,[r5,#28]
        cmp r0,r1
        bne cancel
        add r7,sp,#{200+0x50}
        ldr r1,[r7]
        cmp r1,#1
        bne cancel
        ldr r1,[r7,#4]
        ldr r2,[r7,#8]
        orrs r1,r2
        bne cancel
        ldrb r1,[r7,#0x4e7]
        ldrb r2,[r7,#0x4ec]
        orrs r1,r2
        bne cancel
        ldr r1,[r7,#0x318]
        cmp r1,#1
        bne cancel
        ldr r1,[r7,#0x1f4]
        cmp r1,#1
        bne outside
        ldr r1,[r7,#0x1dc]
        cmp r1,#2
        bne outside
        mov r1,sp
        bl getter
        ldrd r0,r1,[sp,#152]
        orrs.w r2,r0,r1
        beq cancel
        ldrd r2,r3,[r7,#0x170]
        cmp r0,r2
        bne cancel
        cmp r1,r3
        bne cancel
        vldr d0,[sp,#40]
        vcvt.f32.f64 s2,d0
        vmov r0,s2
        ldr r1,[r7,#16]
        cmp r0,r1
        bne cancel
        movs r1,#0
        movt r1,#0x4396
        cmp r0,r1
        bhi cancel
        ldrh r0,[sp,#12]
        ldr r1,[sp,#128]
        ldr r2,[r5]
        cmp r0,#86
        beq drift
        cmp r0,#65
        bne cancel
        cmp r1,#2
        bne cancel
        cmp r6,#1
        bne cancel
        cmp r2,#2
        bne finish
        cmp r8,#2
        bne finish
        movs r1,#3
        b save
    outside:
        ldr r2,[r5]
        cmp r2,#2
        bne cancel
        ldrh r1,[r0,#20]
        cmp r1,#65
        beq finish
        b cancel
    drift:
        cmp r1,#1
        bne cancel
        cmp r2,#3
        blo cancel
        cmp r2,#5
        beq ready
        movs r1,#4
        cmp r8,#0
        it eq
        moveq r1,#5
        b save
    ready:
        cmp r6,#0
        bne finish
        cmp r8,#2
        bne finish
        ldr r2,[sp,#172]
        orr.w r9,r8,r2,lsl #2
        b finish
    cancel:
        movs r1,#0
    save:
        str r1,[r5]
    finish:
        add sp,#176
        pop.w {{r0,r5,r6,r7,r10,lr}}
        b leave
    getter:
        nop.w
    leave:
        nop.w
    """)
    buf[-8:-4]=jump(pc()-8,0x150414)
    buf[-4:]=jump(pc()-4,base.RX)
    check(pc()<=0x6fe000, f'RX size {len(buf)}')
    check(sum(i.size for i in cs.disasm(buf,START))==len(buf),'incomplete instructions')
    return changes,bytes(buf)


def build(data, config):
    from elftools.elf.elffile import ELFFile

    check(sha256(config).hexdigest()==base.CONFIG_SHA and sha256(data).hexdigest()==FIX2,
          'only approved fix2, 484886')
    edits,code=fragments()
    elf=ELFFile(BytesIO(data))
    out=bytearray(data)
    spans={}
    for va,(old,new) in edits.items():
        check(data[va:va+len(new)].hex()==old, f'input {va:x}')
        out[va:va+len(new)]=new
        spans[va]=len(new)
    # Insert one page before RW file data. No moved VAs, new mapping,
    # permission changes, or overlap between code and writable pages.
    split=base.END
    check(not any(data[START:split]),'padding')
    out[split:split]=bytes(4096)
    out[START:START+len(code)]=code
    def plus(off,amount):
        pack_into('<I',out,off,unpack_from('<I',out,off)[0]+amount)
    plus(32,4096)
    for i,p in enumerate(elf.iter_segments()):
        if p['p_offset']>=split:
            plus(elf['e_phoff']+i*elf['e_phentsize']+4,4096)
    for i,s in enumerate(elf.iter_sections()):
        if s['sh_offset']>=split:
            plus(elf['e_shoff']+4096+i*elf['e_shentsize']+16,4096)
    plus(base.RW_SIZE,SPACE)
    plus(base.BSS_SIZE+4096,SPACE)
    pack_into('<II',out,base.SIZE_FIELDS,*([START+len(code)]*2))
    new=ELFFile(BytesIO(out))
    check(list(new.iter_segments())[2].data()==list(elf.iter_segments())[2].data(),'RW content')
    check(new.get_section_by_name('.bss')['sh_size']==elf.get_section_by_name('.bss')['sh_size']+SPACE,'state')
    spans[START]=len(code)
    return bytes(out),spans
