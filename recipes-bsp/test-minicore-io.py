# SPDX-License-Identifier: GPL-3.0-or-later
"""Exercise the production shell against synthetic proc files. No root or devices."""
from pathlib import Path
import subprocess
import tempfile
import unittest

ROOT = Path(__file__).parent
FILES = ROOT / "minicore-realtime-io/files"


class MiniCoreIO(unittest.TestCase):
    def test_interrupt_identity(self):
        with tempfile.TemporaryDirectory() as tmp:
            base = Path(tmp)
            (base / "interrupts").write_text(
                "  20: 0 GIC fead0000.i2c\n  92: 1 GPIO inv_icm45600\n"
                " 121: 2 GIC can0\n 122: 2 GIC can01\n")
            script = (FILES / "minicore-irq").read_text().replace("/proc/", tmp + "/")
            script = """ps() { printf '%s\\n' '90 irq/20-fead0000' '12 irq/92-inv_icm4' '88 irq/121-can0'; }
chrt() { echo "$@"; }
""" + script
            def run(*args):
                return subprocess.run(["sh", "-c", script, "irq", *args], capture_output=True, text=True)
            for number, action, cpu, priority, pid in [
                (20, "fead0000.i2c", "6", "90", "90"),
                (92, "inv_icm45600", "6", "90", "12"),
                (121, "can0", "0", "50", "88"),
            ]:
                path = base / "irq" / str(number) / "smp_affinity_list"
                path.parent.mkdir(parents=True)
                result = run(action, cpu, priority)
                self.assertEqual(result.returncode, 0, result.stderr)
                self.assertEqual(path.read_text(), cpu + "\n")
                self.assertEqual(result.stdout, f"--fifo --pid {priority} {pid}\n")
            for action in ("can", "can01", "missing"):
                self.assertNotEqual(run(action, "0", "50").returncode, 0)
            with (base / "interrupts").open("a") as stream:
                stream.write(" 200: 0 GPIO inv_icm45600\n")
            self.assertNotEqual(run("inv_icm45600", "6", "90").returncode, 0)

    def test_policy(self):
        link = (ROOT / "minicore-network/files/60-minicore-wired.link").read_text()
        self.assertIn("Driver=r8152", link)
        self.assertIn("MACAddressPolicy=persistent", link)
        paths = next(line[5:] for line in link.splitlines() if line.startswith("Path="))
        self.assertEqual(paths.split(), [f"platform-fc880000.usb-usb-0:1.{i}:1.0" for i in (3, 4)])
        rules = (FILES / "75-minicore-io.rules").read_text()
        self.assertIn('KERNELS=="fea60000.can"', rules)
        self.assertIn('KERNELS=="5-0068"', rules)
        can = (FILES / "minicore-can@.service").read_text()
        self.assertIn("bitrate 1000000 sample-point 0.746", can)
        self.assertLess(can.index("dev %i up"), can.index("minicore-irq %i 0 50"))
        imu = (FILES / "minicore-imu.service").read_text()
        for name in ("fead0000.i2c", "inv_icm45600"):
            self.assertIn(f"minicore-irq {name} 6 90", imu)


if __name__ == "__main__":
    unittest.main()
