# SPDX-License-Identifier: GPL-3.0-or-later
DESCRIPTION = "MiniCore onboard USB Ethernet port identity"
LICENSE = "GPL-3.0-or-later"
COMPATIBLE_MACHINE = "^orangepi-cm5-minicore-v2$"
inherit dpkg-raw
MAINTAINER = "RoboForge Build <build@roboforge.invalid>"
DEBIAN_DEPENDS = "udev"
SRC_URI = "file://60-minicore-wired.link"

do_install() {
    install -Dm644 "${WORKDIR}/60-minicore-wired.link" "${D}/usr/lib/systemd/network/60-minicore-wired.link"
}
