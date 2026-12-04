SUMMARY = "LSST's ts_sal infrastructure"
HOMEPAGE = "https://ts-sal.lsst.io"
DESCRIPTION = "Provides tools to generate binding from XML interface files."
LICENSE = "GPL-3.0-or-later"
LIC_FILES_CHKSUM = "file://lsstsal/LICENSE;md5=f13c98c347586aafb27a591c0337b59b"

inherit allarch

SRC_URI = "git://github.com/lsst-ts/ts_sal;protocol=https;branch=main \
    file://0001-usr-env.patch \
    file://0002-setup-kafka.patch \
    file://0003-sal-version.patch \
    file://0004-python3.patch \
    file://0005-cc-and-cxx-removal.patch \
    file://0006-remove-LIBSCHEMAREGISTRY_VCPKG_LIB.patch \
"
SRCREV = "c6a70d6a092778034b2a4f01d7656297c4f19e40"

S = "${WORKDIR}/git"

RDEPENDS:${PN} = "bash tk tcl"

# Skip configuration and compilation steps
do_configure[noexec] = "1"
do_compile[noexec] = "1"

LSST_SDK_INSTALL = "/opt/lsst/tssw/ts_sal"
LSST_SAL_PREFIX = "/opt/lsst/ts_sal"

SYSROOT_DIRS += "/opt/lsst"

do_install() {
  cd ${S} && echo $(git describe --tags --dirty) > "version"

  install -d ${D}${LSST_SDK_INSTALL}/bin
  install -d ${D}${LSST_SDK_INSTALL}/lsstsal
  install -d ${D}${LSST_SAL_PREFIX}/test

  install -m 0755 ${S}/bin/* ${D}${LSST_SDK_INSTALL}/bin
  install -m 0644 ${S}/setupKafka.env ${D}${LSST_SDK_INSTALL}/setupKafka.env
  install -m 0644 ${S}/version ${D}${LSST_SDK_INSTALL}/version

  # set-tai is binary, we don't need it
  rm -f ${D}${LSST_SDK_INSTALL}/bin/set-tai

  # we don't need GUI to view events
  rm -f ${D}${LSST_SDK_INSTALL}/bin/logevent_test_gui

  cp -r ${S}/lsstsal ${D}${LSST_SDK_INSTALL}
}

FILES:${PN} += "${LSST_SDK_INSTALL}/*"
FILES:${PN} += "${LSST_SAL_PREFIX}/test"
