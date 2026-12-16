# SPDX-License-Identifier: GPL-3.0-or-later
DESCRIPTION = "CM5 I2C5 IMU device access"
LICENSE = "GPL-3.0-or-later"
COMPATIBLE_MACHINE = "^orangepi-cm5-minicore-v2$"
inherit dpkg-raw

MAINTAINER = "RoboForge Build <build@roboforge.invalid>"
DEBIAN_COMPAT = "13"
DEBIAN_DEPENDS = "adduser, udev"
SRC_URI = "file://70-cm5-imu.rules file://postinst"

do_install() {
    install -Dm644 "${WORKDIR}/70-cm5-imu.rules" "${D}/usr/lib/udev/rules.d/70-cm5-imu.rules"
}
