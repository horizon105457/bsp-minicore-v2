# SPDX-License-Identifier: GPL-3.0-or-later
# Use only the selected mux and its includes from this layer's pinned checkout.
FILESEXTRAPATHS:prepend:orangepi-cm5-minicore-v2 := "${THISDIR}/../../linux/dts:"
SRC_URI:append:orangepi-cm5-minicore-v2 = " \
    file://rk3588s-orangepi-cm5-minicore.dtsi \
    file://rk3588s-orangepi-cm5-minicore-camera1.dtsi \
    file://rk3588s-orangepi-cm5-minicore-${RF_BSP_VARIANT}.dtsi \
    file://${RF_BSP_VARIANT} \
"
RF_DTS_FILES:append:orangepi-cm5-minicore-v2 = " rk3588s-orangepi-cm5-minicore*.dtsi ${RF_BSP_VARIANT}/*"
