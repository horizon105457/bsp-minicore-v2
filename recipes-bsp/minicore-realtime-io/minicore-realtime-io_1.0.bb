# SPDX-License-Identifier: GPL-3.0-or-later
DESCRIPTION = "Optional MiniCore I2C5 IMU and classic CAN realtime policy"
LICENSE = "GPL-3.0-or-later"
COMPATIBLE_MACHINE = "^orangepi-cm5-minicore-v2$"
inherit dpkg-raw
MAINTAINER = "RoboForge Build <build@roboforge.invalid>"
DEBIAN_DEPENDS = "iproute2, procps, util-linux, systemd, udev"
SRC_URI = "file://75-minicore-io.rules file://minicore-can@.service file://minicore-imu.service file://minicore-irq"

python () {
    if (d.getVar("RF_HW_IMU") != "1" or d.getVar("RF_KERNEL_PROFILE") != "rt"
            or d.getVar("RF_FEATURE_REALTIME_MODE") != "isolated"):
        raise bb.parse.SkipRecipe("MiniCore realtime IO requires I2C5 and isolated RT")
}

do_install() {
    install -Dm644 "${WORKDIR}/75-minicore-io.rules" "${D}/usr/lib/udev/rules.d/75-minicore-io.rules"
    for unit in minicore-can@.service minicore-imu.service; do
        install -Dm644 "${WORKDIR}/$unit" "${D}/usr/lib/systemd/system/$unit"
    done
    install -Dm755 "${WORKDIR}/minicore-irq" "${D}/usr/libexec/minicore-irq"
}
