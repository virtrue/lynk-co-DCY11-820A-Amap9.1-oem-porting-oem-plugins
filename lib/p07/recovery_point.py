"""DCY11 69A ARMv7, mode 2 / Pos_Func 484886: ordinary-only GPS recovery.

The separate speedometer delivery precedes the ordinary packet. Once this
loaded library has forwarded any meter input, defer to the original policy.
No speed, time, pointer, camera state or cross-process data is retained.
Addresses are even Thumb ELF VAs. This specific image maps RX at file offset 0.
"""
from hashlib import sha256
from io import BytesIO
from struct import pack_into, unpack_from

SO = "lib/armeabi-v7a/libhsl.so"
ORIGINAL = "c3d8fb7c5ddc74a7220a1ba993cb7af2eb7cb0806e45c3a8ef372d04a65c5b46"
RX, END = 0x6fdbd8, 0x6fde68
SITE = 0x3c0a1a
SIZE_FIELDS = 0x64
METER_SITE = 0x15393e
METER_CODE = RX+0x140
CHECK = 0x6fdcd4
SEEN = 0x73d4e0  # new aligned zero-fill word beyond the original RW segment
RW_SIZE, BSS_SIZE = 0x88, 0x72a318
CONFIG_SHA = "baaa45714e03bf4f2a1142763ec0e76733ba332a82f7cb997bea002b91bc9870"


def require(ok, name):
    if not ok:
        raise ValueError(name)


def code():
    from capstone import Cs, CS_ARCH_ARM, CS_MODE_THUMB
    from keystone import Ks, KS_ARCH_ARM, KS_MODE_THUMB

    ks = Ks(KS_ARCH_ARM, KS_MODE_THUMB)
    cs = Cs(CS_ARCH_ARM, CS_MODE_THUMB)

    def branch(src, dst):
        data = bytes(ks.asm(f"b.w #{dst}", src)[0])
        op, = cs.disasm(data, src)
        require(len(data) == 4 and op.mnemonic == "b.w" and op.op_str == f"#{dst:#x}", "branch")
        return data

    # Only enter the caller's frame after verifying the saved Thumb return
    # address in the current frame. Compare relative distances, not load VAs.
    # Guide frame: 0x628; UpdatePosStatus: 0x50. Both Guide thunks tail-call.
    def caller(slot, lr):
        distance = RX + 4 - lr
        return f"""
            ldr r1,[sp,#{slot}]
            sub.w r1,r3,r1
            movw r2,#{distance & 0xffff}
            movt r2,#{distance >> 16}
            cmp r1,r2
            bne stock
        """

    def address(reg, start):
        # PC at the high-register ADD is start + 8 + 4, plus load bias.
        d = SEEN - start - 12
        return f"movw {reg},#{d & 65535}; movt {reg},#{d >> 16}; add {reg},pc"

    # Pos::SpeedometerDataNotify, directly before service dispatch. Only the
    # existing success path gets here. R0 and R1 are both reloaded by stock
    # instructions before their next use. Aligned idempotent store, no reset
    # on a missing meter event, stale location, object replacement or wrap.
    meter = bytes(ks.asm(f"""
        {address('r0', METER_CODE)}
        mov.w r1,#1
        str r1,[r0]
        dmb ish
        ldr.w r0,[r8,#0x764]
    """, METER_CODE)[0])
    require(meter[-4:].hex()=="d8f86407", "meter load")
    meter += branch(METER_CODE+len(meter), METER_SITE+4)

    # The synchronous GpsDataNotify call still owns the packet copied at
    # 14e1c2, submitted at 14e2a2 and speed-adjusted in place at 14e362.
    # No read of the shared, concurrently replaceable Pos packet cache.
    packet = 0x628 + 0x50 + 0x398
    loc = 0x50
    body = bytes(ks.asm(f"""
        mov r3,pc
        mov ip,r0
        ldrb.w r0,[r0,#0x754]
        cmp r0,#1
        bne stock
        cmp r8,#2
        bne stock
        {caller(0x624, 0x39a7cb)}
        {caller(0x674, 0x14f0e1)}
        ldr r1,[sp,#0x608]
        cmp r1,#1
        bne stock
        ldr r1,[sp,#0x658]
        cmp r1,ip
        bne stock
        ldr r1,[ip,#0x760]
        cmp r1,#2
        bne stock
        ldr r1,[r4,#0x1a4]
        cmp r1,#0
        bne stock
        ldr r1,[r4,#0x310]
        cmp r1,#0
        bne stock
        ldr r1,[sp,#{loc}]
        cmp r1,#1
        bne stock
        ldr r1,[sp,#{loc+4}]
        ldr r2,[sp,#{loc+8}]
        orrs r1,r2
        bne stock
        ldrb.w r1,[sp,#{loc+0x4e7}]
        ldrb.w r2,[sp,#{loc+0x4ec}]
        orrs r1,r2
        bne stock
        ldr r1,[sp,#{loc+0x1dc}]
        cmp r1,#2
        bne stock
        ldr r1,[sp,#{loc+0x1f4}]
        cmp r1,#1
        bne stock
        ldr r1,[sp,#{loc+0x318}]
        cmp r1,#1
        bne stock
        ldrh.w r1,[sp,#{packet+12}]
        cmp r1,#65
        bne stock
        ldr r1,[sp,#{packet+0x80}]
        cmp r1,#2
        bne stock
        ldr r1,[sp,#{loc+0x170}]
        ldr r2,[sp,#{loc+0x174}]
        orrs.w r3,r1,r2
        beq stock
        ldr r3,[sp,#{loc+0x168}]
        ldr ip,[sp,#{loc+0x16c}]
        subs r1,r3,r1
        sbcs.w r2,ip,r2
        blo stock
        orrs r1,r2
        beq stock
        ldr r1,[sp,#{packet+0x98}]
        ldr r2,[sp,#{packet+0x9c}]
        subs r1,r1,r3
        sbcs.w r2,r2,ip
        blo stock
        ldr r1,[r4,#0x2fc]
        subs r2,r1,#1
        cmp r2,#253
        bhi stock
        addw r3,sp,#{packet}
        vldr d0,[r3,#40]
        vcmp.f64 d0,#0
        vmrs apsr_nzcv,fpscr
        ble stock
        vmov s2,r1
        vcvt.f64.s32 d1,s2
        vcmp.f64 d0,d1
        vmrs apsr_nzcv,fpscr
        bhi stock
        {address('r2', CHECK)}
        dmb ish
        ldr r1,[r2]
        dmb ish
        cmp r1,#0
        bne stock
        mov.w r8,#0
        mov r9,r11
    stock:
        nop
    """, RX)[0])
    body = body[:-2] + branch(RX+len(body)-2, SITE+4)
    ops = list(cs.disasm(body,RX))
    require(ops[0].op_str == "r3, pc" and ops[2].bytes.hex() == "90f85407", "GPS load")
    require(sum(i.size for i in ops)==len(body) and RX+len(body)<=METER_CODE, "code layout")
    require(METER_CODE+len(meter)<=END, "meter layout")
    for data,start,pc,reg in ((body,RX,CHECK,'r2'),(meter,METER_CODE,METER_CODE,'r0')):
        ins = [i for i in cs.disasm(data,start) if pc<=i.address<pc+10]
        require([i.mnemonic for i in ins]==['movw','movt','add'] and
                ins[-1].address==pc+8 and ins[-1].op_str==reg+', pc', 'PIC addressing')
        lo,hi=(int(i.op_str.split('#')[1],0) for i in ins[:2])
        require(pc+12+lo+(hi<<16)==SEEN,'meter flag VA')
    require(all(i.op_str == f"#{ops[-1].address:#x}" for i in ops[:-1]
                if i.mnemonic.startswith("b")), "fallback target")
    return branch(SITE,RX),body,branch(METER_SITE,METER_CODE),meter


def build(data, config):
    """Same (member, blocks) convention as speed_text; never write input files."""
    from elftools.elf.elffile import ELFFile

    require(sha256(config).hexdigest()==CONFIG_SHA, "requires approved DCY11 484886 config")
    require(sha256(data).hexdigest()==ORIGINAL, "requires unmodified 69A HSL 1.1")
    elf = ELFFile(BytesIO(data))
    loads = [p for p in elf.iter_segments() if p["p_type"]=="PT_LOAD"]
    require([(p["p_offset"],p["p_vaddr"],p["p_flags"]) for p in loads] ==
            [(0,0,5),(END,END+0x1000,6)], "unexpected load layout")
    require(unpack_from("<II",data,SIZE_FIELDS)==(RX,RX) and not any(data[RX:END]), "RX tail")
    require(data[SITE:SITE+4].hex()=="90f85407" and unpack_from("<d",data,0x3c0b20)==(1.1,),
            "Guide identity")
    bss=elf.get_section_by_name(".bss")
    require(bss["sh_type"]=="SHT_NOBITS" and bss["sh_addr"]+bss["sh_size"]==SEEN and
            loads[1]["p_vaddr"]+loads[1]["p_memsz"]==SEEN and SEEN%4==0 and
            (SEEN-1)//4096==(SEEN+3)//4096, "RW boundary")
    require(elf["e_shoff"]+elf.get_section_index(".bss")*elf["e_shentsize"]+20==BSS_SIZE
            and elf["e_phoff"]+2*elf["e_phentsize"]+20==RW_SIZE, "size field layout")
    require(data[METER_SITE:METER_SITE+4].hex()=="d8f86407","speedometer dispatch")
    jump,body,other,meter = code()
    out = bytearray(data)
    stop = METER_CODE+len(meter)
    pack_into("<II",out,SIZE_FIELDS,stop,stop)
    pack_into("<I",out,RW_SIZE,loads[1]["p_memsz"]+4)
    pack_into("<I",out,BSS_SIZE,bss["sh_size"]+4)
    out[METER_SITE:METER_SITE+4] = other
    out[SITE:SITE+4] = jump
    out[RX:RX+len(body)] = body
    out[METER_CODE:stop] = meter
    require(len(out)==len(data) and (stop-1)//4096==(RX-1)//4096, "page changed")
    return bytes(out), {"rx_size":(SIZE_FIELDS,8),"rw_memsz":(RW_SIZE,4),
                        "meter_site":(METER_SITE,4),"guide":(SITE,4),
                        "recovery":(RX,len(body)),"meter":(METER_CODE,len(meter)),
                        "bss_size":(BSS_SIZE,4)}
