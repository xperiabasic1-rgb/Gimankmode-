import importlib.util
import pathlib
import tempfile
import unittest
from unittest.mock import patch

MODULE = pathlib.Path(__file__).resolve().parents[1] / "tools" / "native_elf_audit.py"
SPEC = importlib.util.spec_from_file_location("native_elf_audit", MODULE)
AUDIT = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(AUDIT)

class NativeElfAuditTests(unittest.TestCase):
    def test_extracts_architecture_dependencies_and_undefined_symbols(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = pathlib.Path(tmp)
            libdir = root / "lib" / "arm64-v8a"
            libdir.mkdir(parents=True)
            binary = libdir / "libsample.so"
            binary.write_bytes(b"not executed; readelf is mocked")
            def fake_readelf(args, path):
                if args == ["-h"]:
                    return "Class: ELF64\nMachine: AArch64\n"
                if args == ["-d"]:
                    return " 0x00000001 (NEEDED) Shared library: [liblog.so]\n 0x0000000e (SONAME) Library soname: [libsample.so]\n"
                if args == ["-Ws"]:
                    return "  1: 0000 0 FUNC GLOBAL DEFAULT UND __android_log_print\n"
                raise AssertionError(args)
            with patch.object(AUDIT, "run_readelf", side_effect=fake_readelf):
                result = AUDIT.inspect(binary, root)
        self.assertEqual(result["machine"], "AArch64")
        self.assertEqual(result["elf_class"], "ELF64")
        self.assertEqual(result["needed"], ["liblog.so"])
        self.assertEqual(result["undefined_symbols"], ["__android_log_print"])

if __name__ == "__main__":
    unittest.main()
