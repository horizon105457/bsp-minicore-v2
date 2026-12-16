# SPDX-License-Identifier: GPL-3.0-or-later
DESCRIPTION = "OV13855 reference IQ profile for ISP30"
require recipes-multimedia/rkaiq/rkaiq.inc

do_install() {
    iq="etc/iqfiles/ov13855_CMK-OT2016-FV1_default.json"
    install -d "${D}/etc/iqfiles"
    dpkg-deb --fsys-tarfile "${RKAIQ_INPUT}" | tar -xO "./$iq" > "${D}/$iq"
    echo "9caf5e94d586e109a14a4b1eb4310d7024b9f79096119972e96086bc452bc389  ${D}/$iq" | sha256sum -c -
}
