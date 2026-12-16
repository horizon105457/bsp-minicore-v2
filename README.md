# OrangePi CM5 board support

Board inputs for the RK3588S CM5 module and MiniCore v2 carrier. The
Linux and U-Boot source trees remain separate upstream inputs. This repo
contains no kernel tree, binary firmware, product policy or runtime loader.

## Carrier-only integration

For the shared RK3588 kernel, RoboForge supplies the CM5 core DTSIs and
the CM5 U-Boot target. Only the MiniCore DTB build consumes this repository.
Use the `linux/dts/*-minicore*.dtsi` fragments and the Kbuild and DTS of
one selected mux directory. Let extlinux supply the kernel command line.
The other files below remain for earlier standalone consumers.

## Linux

Use the Rockchip 6.12.69 tree at `008bd5ef4fac` with the RoboForge
driver series. The CM5 module includes the vendor SoC, RK806 and Linux
DTSIs and supplies regulator, CPU, NPU, eMMC and video configuration.
The MiniCore carrier supplies the 5 V rail, SD, display, USB, CAN, SPI
and CAM1 wiring. Both top-level files include the single-rail CM5 GPU
description last to preserve the original ordering of root nodes.

Select one directory for GPIO1_B6/B7. The selection is independent of
the kernel preemption profile.

| Directory | Wiring |
| --- | --- |
| `linux/dts/uart1` | UART1 M1 enabled, I²C5 disabled |
| `linux/dts/i2c5` | UART1 disabled, I²C5 M3 at 400 kHz, ICM45686 at 0x68, INT1 on GPIO1_A7 |

Merge `linux/cm5.cfg` with the SoC and kernel profile fragments.
Stage `linux/dts/*.dtsi` and the selected directory's files side by side
in `arch/arm64/boot/dts/rockchip/` of a disposable Linux build tree.
The selected Kbuild takes precedence over the vendor Makefile and lists
only the final DTB for compilation and installation. The common filename
is `rk3588s-orangepi-cm5-minicore.dtb`. Keep the variants in separate
build trees.

To compose a **future** variant at build time, give its base DTS a distinct
stem, add the required .dtso files alongside it and specify an ordered
composite in that variant's Kbuild. For example, given base.dts and
expansion.dtso, add the following line next to the existing dtb target.

```make
rk3588s-orangepi-cm5-minicore-dtbs := base.dtb expansion.dtbo
```

Linux scripts/Makefile.dtbs invokes fdtoverlay. Only the final .dtb belongs
in dtb-y. Check wiring conflicts and validate the merged tree when adding a
variant. Neither current variant requires overlays.

## U-Boot

Apply `u-boot/0001-cm5-board.patch` to a disposable Radxa U-Boot
`626641495893` checkout and select `orangepi-cm5-minicore-rk3588s_defconfig`.
The RK3588 SPLL patch and rkbin selection belong to the SoC integration.

## Provenance and licensing

Derived from the RK-Robot-SDK MiniCore v2 integration via RoboForge.
CM5 and CAM1 resources were adapted from Orange Pi OP6.1
`f6eedab0cbe9b4be3f855661a0a7e7008812d40a`. See the device tree comments
for GPU origins and camera limitations. The board patch identifies the
original U-Boot object. Existing notices and file-level licenses apply.
Linux DTS and DTSI files retain GPL-2.0-or-later OR MIT terms. The U-Boot
board patch uses GPL-2.0-or-later with its embedded dual-license notices.
Kbuild files use GPL-2.0-only. This README and the kernel config fragment
use GPL-3.0-or-later. License texts are under LICENSES/.
