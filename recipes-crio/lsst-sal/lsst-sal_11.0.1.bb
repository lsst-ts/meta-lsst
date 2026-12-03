SUMMARY = "LSST's ts_sal infrastructure"
HOMEPAGE = "https://ts-sal.lsst.io"
DESCRIPTION = "Provides tools to generate binding from XML interface files."
LICENSE = "GPL-3.0-or-later"
LIC_FILES_CHKSUM = "file://lsstsal/LICENSE;md5=f13c98c347586aafb27a591c0337b59b"

inherit allarch

SRC_URI = "git://github.com/lsst-ts/ts_sal;protocol=https;branch=main \
    file://0001-usr-env.patch \
"
SRCREV = "c6a70d6a092778034b2a4f01d7656297c4f19e40"

S = "${WORKDIR}/git"

RDEPENDS:${PN} = "bash tk tcl"

# Skip configuration and compilation steps
do_configure[noexec] = "1"
do_compile[noexec] = "1"

LSST_SDK_INSTALL = "/opt/lsst/tssw/ts_sal"
LSST_SAL_PREFIX = "/opt/lsst/ts_sal"

do_install() {
  install -d ${D}${LSST_SDK_INSTALL}/bin
  install -d ${D}${LSST_SDK_INSTALL}/lsstsal
  install -d ${D}${LSST_SAL_PREFIX}

  install -m 0755 ${S}/bin/* ${D}${LSST_SDK_INSTALL}/bin

  # set-tai is binary, we don't need it
  rm -f ${D}${LSST_SDK_INSTALL}/bin/set-tai

  # we don't need GUI to view events
  rm -f ${D}${LSST_SDK_INSTALL}/bin/logevent_test_gui

  cp -r ${S}/lsstsal ${D}${LSST_SDK_INSTALL}
}

FILES:${PN} += "${LSST_SDK_INSTALL}/*"
FILES:${PN} += "${LSST_SAL_PREFIX}"
