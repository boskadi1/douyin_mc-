from __future__ import annotations

import io
import struct
import sys
import zipfile
from pathlib import Path


CLASS_ENTRY = "de/mcjunky33/BrowsermodMCEFClient.class"


def u2(data, pos):
    return struct.unpack_from(">H", data, pos)[0], pos + 2


def u4(data, pos):
    return struct.unpack_from(">I", data, pos)[0], pos + 4


def p2(value):
    return struct.pack(">H", value & 0xFFFF)


def p4(value):
    return struct.pack(">I", value & 0xFFFFFFFF)


class ClassFile:
    def __init__(self, data: bytes):
        self.data = data
        self.cp = [None]
        pos = 0
        magic, pos = u4(data, pos)
        if magic != 0xCAFEBABE:
            raise ValueError("Not a class file")
        self.header = data[:8]
        cp_count, pos = u2(data, 8)
        i = 1
        while i < cp_count:
            tag = data[pos]
            pos += 1
            if tag == 1:
                length, pos = u2(data, pos)
                raw = data[pos:pos + length]
                pos += length
                self.cp.append({"tag": tag, "raw": raw, "text": raw.decode("utf-8")})
            elif tag in (3, 4):
                raw = data[pos:pos + 4]
                pos += 4
                self.cp.append({"tag": tag, "raw": raw})
            elif tag in (5, 6):
                raw = data[pos:pos + 8]
                pos += 8
                self.cp.append({"tag": tag, "raw": raw})
                self.cp.append(None)
                i += 1
            elif tag in (7, 8, 16, 19, 20):
                raw = data[pos:pos + 2]
                pos += 2
                self.cp.append({"tag": tag, "raw": raw})
            elif tag in (9, 10, 11, 12, 18):
                raw = data[pos:pos + 4]
                pos += 4
                self.cp.append({"tag": tag, "raw": raw})
            elif tag == 15:
                raw = data[pos:pos + 3]
                pos += 3
                self.cp.append({"tag": tag, "raw": raw})
            else:
                raise ValueError(f"Unsupported constant pool tag {tag}")
            i += 1
        self.after_cp = pos

    def cp_bytes(self):
        out = bytearray(self.header)
        out += p2(len(self.cp))
        i = 1
        while i < len(self.cp):
            entry = self.cp[i]
            if entry is None:
                i += 1
                continue
            out.append(entry["tag"])
            if entry["tag"] == 1:
                out += p2(len(entry["raw"]))
            out += entry["raw"]
            i += 1
        return bytes(out)

    def find_utf8(self, text: str) -> int | None:
        for idx, entry in enumerate(self.cp):
            if entry and entry["tag"] == 1 and entry["text"] == text:
                return idx
        return None

    def add_utf8(self, text: str) -> int:
        found = self.find_utf8(text)
        if found:
            return found
        raw = text.encode("utf-8")
        self.cp.append({"tag": 1, "raw": raw, "text": text})
        return len(self.cp) - 1

    def add_class(self, name: str) -> int:
        name_idx = self.add_utf8(name)
        raw = p2(name_idx)
        for idx, entry in enumerate(self.cp):
            if entry and entry["tag"] == 7 and entry["raw"] == raw:
                return idx
        self.cp.append({"tag": 7, "raw": raw})
        return len(self.cp) - 1

    def add_name_type(self, name: str, desc: str) -> int:
        raw = p2(self.add_utf8(name)) + p2(self.add_utf8(desc))
        for idx, entry in enumerate(self.cp):
            if entry and entry["tag"] == 12 and entry["raw"] == raw:
                return idx
        self.cp.append({"tag": 12, "raw": raw})
        return len(self.cp) - 1

    def add_ref(self, tag: int, owner: str, name: str, desc: str) -> int:
        raw = p2(self.add_class(owner)) + p2(self.add_name_type(name, desc))
        for idx, entry in enumerate(self.cp):
            if entry and entry["tag"] == tag and entry["raw"] == raw:
                return idx
        self.cp.append({"tag": tag, "raw": raw})
        return len(self.cp) - 1

    def utf8(self, idx: int) -> str:
        return self.cp[idx]["text"]


def skip_attrs(data, pos):
    count, pos = u2(data, pos)
    for _ in range(count):
        _, pos = u2(data, pos)
        length, pos = u4(data, pos)
        pos += length
    return pos


def branch(code, patches, op, label):
    start = len(code)
    code.append(op)
    code.extend(b"\0\0")
    patches.append((start, label))


def ref(code, op, idx):
    code.append(op)
    code.extend(p2(idx))


def make_code(cf: ClassFile) -> bytes:
    this_class = cf.add_class("de/mcjunky33/BrowsermodMCEFClient")
    tab_manager_class = cf.add_class("de/mcjunky33/TabManager")
    get_tm = cf.add_ref(10, "de/mcjunky33/BrowserScreen", "getTabManager", "()Lde/mcjunky33/TabManager;")
    get_current = cf.add_ref(10, "de/mcjunky33/TabManager", "getCurrent", "()Lde/mcjunky33/TabManager$BrowserTab;")
    browser_field = cf.add_ref(9, "de/mcjunky33/TabManager$BrowserTab", "browser", "Lcom/cinemamod/mcef/MCEFBrowser;")
    send_press = cf.add_ref(10, "com/cinemamod/mcef/MCEFBrowser", "sendKeyPress", "(IJI)V")
    send_release = cf.add_ref(10, "com/cinemamod/mcef/MCEFBrowser", "sendKeyRelease", "(IJI)V")
    stack_map_table = cf.add_utf8("StackMapTable")

    code = bytearray()
    labels = {}
    patches = []

    def mark(label):
        labels[label] = len(code)

    # TabManager manager = BrowserScreen.getTabManager();
    ref(code, 0xB8, get_tm)
    code.append(0x4E)  # astore_3

    # if manager/current/browser null return
    code.append(0x2D)
    branch(code, patches, 0xC6, "ret")
    code.append(0x2D)
    ref(code, 0xB6, get_current)
    branch(code, patches, 0xC6, "ret")
    code.append(0x2D)
    ref(code, 0xB6, get_current)
    ref(code, 0xB4, browser_field)
    branch(code, patches, 0xC6, "ret")

    def load_browser():
        code.append(0x2D)
        ref(code, 0xB6, get_current)
        ref(code, 0xB4, browser_field)

    def send_key(key_code):
        load_browser()
        code.append(0x11); code.extend(p2(key_code))
        code.append(0x09)
        code.append(0x03)
        ref(code, 0xB6, send_press)

        load_browser()
        code.append(0x11); code.extend(p2(key_code))
        code.append(0x09)
        code.append(0x03)
        ref(code, 0xB6, send_release)

    # amount > 0 means the BrowserMod "scroll up" key, mapped to ArrowUp.
    code.append(0x27)  # dload_1
    code.append(0x0E)  # dconst_0
    code.append(0x98)  # dcmpg
    branch(code, patches, 0x9E, "down")
    send_key(265)
    branch(code, patches, 0xA7, "ret")
    mark("down")
    send_key(264)

    mark("ret")
    code.append(0xB1)

    for start, label in patches:
        code[start + 1:start + 3] = p2(labels[label] - start)

    def verification_object(cp_index):
        return bytes([7]) + p2(cp_index)

    # full_frame at each branch target. Locals are:
    #   0=this, 1/2=double amount, 3=TabManager manager
    locals_info = verification_object(this_class) + bytes([3]) + verification_object(tab_manager_class)

    stack_map = bytearray()
    stack_map += p2(2)
    stack_map.append(255)
    stack_map += p2(labels["down"])
    stack_map += p2(3)
    stack_map += locals_info
    stack_map += p2(0)
    stack_map.append(255)
    stack_map += p2(labels["ret"] - labels["down"] - 1)
    stack_map += p2(3)
    stack_map += locals_info
    stack_map += p2(0)

    body = bytearray()
    body += p2(5)          # max_stack
    body += p2(4)          # max_locals
    body += p4(len(code))
    body += code
    body += p2(0)          # exceptions
    body += p2(1)          # attrs
    body += p2(stack_map_table)
    body += p4(len(stack_map))
    body += stack_map
    return bytes(body)


def patch_class(data: bytes) -> bytes:
    cf = ClassFile(data)
    pos = cf.after_cp
    body_start = pos
    pos += 6
    interfaces, pos = u2(data, pos)
    pos += interfaces * 2
    fields, pos = u2(data, pos)
    for _ in range(fields):
        pos += 6
        pos = skip_attrs(data, pos)
    methods_count_pos = pos
    methods, pos = u2(data, pos)
    out_methods = bytearray()
    code_name = cf.add_utf8("Code")
    patched = False

    for _ in range(methods):
        access, pos = u2(data, pos)
        name, pos = u2(data, pos)
        desc, pos = u2(data, pos)
        attr_count, pos = u2(data, pos)
        attrs = []
        for _ in range(attr_count):
            attr_name, pos = u2(data, pos)
            length, pos = u4(data, pos)
            attrs.append((attr_name, data[pos:pos + length]))
            pos += length

        if cf.utf8(name) == "sendScroll" and cf.utf8(desc) == "(D)V":
            attrs = [(code_name, make_code(cf))]
            patched = True

        out_methods += p2(access) + p2(name) + p2(desc) + p2(len(attrs))
        for attr_name, attr_body in attrs:
            out_methods += p2(attr_name) + p4(len(attr_body)) + attr_body

    if not patched:
        raise RuntimeError("sendScroll(D)V not found")

    return cf.cp_bytes() + data[body_start:methods_count_pos] + p2(methods) + bytes(out_methods) + data[pos:]


def main():
    jar = Path(sys.argv[1])
    backup = jar.with_suffix(jar.suffix + ".bak")
    if not backup.exists():
        backup.write_bytes(jar.read_bytes())

    with zipfile.ZipFile(jar, "r") as zin:
        entries = [(item, zin.read(item.filename)) for item in zin.infolist()]

    out = io.BytesIO()
    with zipfile.ZipFile(out, "w", zipfile.ZIP_DEFLATED) as zout:
        for item, content in entries:
            if item.filename == CLASS_ENTRY:
                content = patch_class(content)
            zi = zipfile.ZipInfo(item.filename)
            zi.date_time = item.date_time
            zi.external_attr = item.external_attr
            zi.compress_type = zipfile.ZIP_DEFLATED
            zout.writestr(zi, content)
    jar.write_bytes(out.getvalue())
    print(f"Patched {jar}")
    print(f"Backup  {backup}")


if __name__ == "__main__":
    main()
