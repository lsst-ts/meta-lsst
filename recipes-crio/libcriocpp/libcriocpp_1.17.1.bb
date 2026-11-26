LICENSE = "GPL-3.0-only"
LIC_FILES_CHKSUM = "file://LICENSE;md5=d32239bcb673463ab874e80d47fae504"

SRC_URI = "git://github.com/lsst-ts/ts_cRIOcpp;protocol=https;branch=main"
SRCREV = "7aec2474d777cb62a2824341b7a8bfe33f1b7675"

S = "${WORKDIR}/git"

DEPENDS = "spdlog yaml-cpp readline catch2"

inherit cmake
