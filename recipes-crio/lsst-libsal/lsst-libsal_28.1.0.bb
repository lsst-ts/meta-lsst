SUMMARY = "LSST's ts_sal infrastructure"
HOMEPAGE = "https://ts-xml.lsst.io"
DESCRIPTION = "Provides tools to generate binding from XML interface files."
LICENSE = "GPL-3.0-or-later"
LIC_FILES_CHKSUM = "file://LICENSE;md5=1ebbd3e34237af26da5dc08a4e440464"

SRC_URI = "git://github.com/lsst-ts/ts_xml;protocol=https;branch=main"
SRCREV = "9a21ee2e11dba18b358e2371fdc44af1e633092a"

PV = "28.1.0"

S = "${WORKDIR}/git"

inherit python3native pkgconfig

DEPENDS += "lsst-sal lsst-xml-native tcl-native tcllib-native avro-c++ avro-c++-native librdkafka libschemaregistry"
DEPENDS += "abseil-cpp bzip2 curl cyrus-sasl libcpr lz4 openssl snappy zlib zstd"

RDEPENDS:${PN} = "lsst-xml"

PACKAGES =+ "${PN}-mtm1m3 ${PN}-mtm1m3-dev ${PN}-mtm1m3-staticdev"
PACKAGES =+ "${PN}-mtm1m3ts ${PN}-mtm1m3ts-dev ${PN}-mtm1m3ts-staticdev"
PACKAGES =+ "${PN}-mtmount ${PN}-mtmount-dev ${PN}-mtmount-staticdev"
PACKAGES =+ "${PN}-mtvms ${PN}-mtvms-dev ${PN}-mtvms-staticdev"

RDEPENDS:${PN}-mtm1m3 += "${PN}"
RDEPENDS:${PN}-mtm1m3-dev += "${PN}-mtm1m3 ${PN}-dev"
RDEPENDS:${PN}-mtm1m3-staticdev += "${PN}-mtm1m3-dev ${PN}-dev"

RDEPENDS:${PN}-mtm1m3ts += "${PN}"
RDEPENDS:${PN}-mtm1m3ts-dev += "${PN}-mtm1m3ts ${PN}-dev"
RDEPENDS:${PN}-mtm1m3ts-staticdev += "${PN}-mtm1m3ts-dev ${PN}-dev"

RDEPENDS:${PN}-mtmount += "${PN}"
RDEPENDS:${PN}-mtmount-dev += "${PN}-mtmount ${PN}-dev"
RDEPENDS:${PN}-mtmount-staticdev += "${PN}-mtmount-dev ${PN}-dev"

RDEPENDS:${PN}-mtvms += "${PN}"
RDEPENDS:${PN}-mtvms-dev += "${PN}-mtvms ${PN}-dev"
RDEPENDS:${PN}-mtvms-staticdev += "${PN}-mtvms-dev ${PN}-dev"

LSST_SDK_INSTALL = "${STAGING_DIR_HOST}/opt/lsst/tssw/ts_sal"
LSST_SAL_PREFIX = "${WORKDIR}/build"

do_compile() {
  export LSST_SDK_INSTALL=${LSST_SDK_INSTALL}
  export LSST_SAL_PREFIX=${LSST_SAL_PREFIX}

  mkdir -p ${LSST_SAL_PREFIX}

  . ${LSST_SDK_INSTALL}/setupKafka.env

  export SAL_WORK_DIR=${LSST_SAL_PREFIX}
  export TS_XML_DIR=${S}
  export LSST_KAFKA_IP=127.0.0.1
  export LSST_SCHEMA_REGISTRY_URL=https://127.0.0.1/schema-registry
  export LSST_KAFKA_HOST=localhost
  export LSST_KAFKA_BROKER_PORT=9094
  export LSST_KAFKA_PREFIX=test

  export TCLLIBPATH="${STAGING_DIR_HOST}/usr/lib/tcl8.6/tcllib2.0"

  # Compile with all CPUs
  alias make="make -j"

  salgeneratorKafka generate verbose cpp MTM1M3
  salgeneratorKafka generate verbose cpp MTM1M3TS
  salgeneratorKafka generate verbose cpp MTMount
  salgeneratorKafka generate verbose cpp MTVMS

  # compile .so from objects
  B = "${LSST_SAL_PREFIX}"

  ${CXX} ${CXXFLAGS} -shared ${LDFLAGS} ${LSST_SAL_PREFIX}/MTM1M3/cpp/src/.obj/SAL_MTM1M3.o -o ${LSST_SAL_PREFIX}/lib/libSAL_MTM1M3.so
  ${CXX} ${CXXFLAGS} -shared ${LDFLAGS} ${LSST_SAL_PREFIX}/MTM1M3TS/cpp/src/.obj/SAL_MTM1M3TS.o -o ${LSST_SAL_PREFIX}/lib/libSAL_MTM1M3TS.so
  ${CXX} ${CXXFLAGS} -shared ${LDFLAGS} ${LSST_SAL_PREFIX}/MTMount/cpp/src/.obj/SAL_MTMount.o -o ${LSST_SAL_PREFIX}/lib/libSAL_MTMount.so
  ${CXX} ${CXXFLAGS} -shared ${LDFLAGS} ${LSST_SAL_PREFIX}/MTVMS/cpp/src/.obj/SAL_MTVMS.o -o ${LSST_SAL_PREFIX}/lib/libSAL_MTVMS.so
}

do_install() {
  install -d ${D}${libdir}
  install ${LSST_SAL_PREFIX}/lib/libSAL*.a ${D}${libdir}
  install ${LSST_SAL_PREFIX}/lib/libSAL*.so ${D}${libdir}

  install -d ${D}${includedir}/lsst-libsal
  install ${LSST_SAL_PREFIX}/*.h ${D}${includedir}/lsst-libsal

  install -d ${D}${includedir}/lsst-libsal/MTM1M3
  install ${LSST_SAL_PREFIX}/MTM1M3/cpp/src/*.h ${D}${includedir}/lsst-libsal/MTM1M3
  install ${LSST_SAL_PREFIX}/MTM1M3/cpp/src/*.hh ${D}${includedir}/lsst-libsal/MTM1M3

  install -d ${D}${includedir}/lsst-libsal/MTM1M3TS
  install ${LSST_SAL_PREFIX}/MTM1M3TS/cpp/src/*.h ${D}${includedir}/lsst-libsal/MTM1M3TS
  install ${LSST_SAL_PREFIX}/MTM1M3TS/cpp/src/*.hh ${D}${includedir}/lsst-libsal/MTM1M3TS

  install -d ${D}${includedir}/lsst-libsal/MTMount
  install ${LSST_SAL_PREFIX}/MTMount/cpp/src/*.h ${D}${includedir}/lsst-libsal/MTMount
  install ${LSST_SAL_PREFIX}/MTMount/cpp/src/*.hh ${D}${includedir}/lsst-libsal/MTMount

  install -d ${D}${includedir}/lsst-libsal/MTVMS
  install ${LSST_SAL_PREFIX}/MTVMS/cpp/src/*.h ${D}${includedir}/lsst-libsal/MTVMS
  install ${LSST_SAL_PREFIX}/MTVMS/cpp/src/*.hh ${D}${includedir}/lsst-libsal/MTVMS
}

FILES:${PN}-dev = "${includedir}/lsst-libsal/*.h"

FILES:${PN}-mtm1m3 = "${libdir}/libSAL_MTM1M3.so"
FILES:${PN}-mtm1m3-dev = "${includedir}/lsst-libsal/MTM1M3/*"
FILES:${PN}-mtm1m3-staticdev = "${libdir}/libSAL_MTM1M3.a"

FILES:${PN}-mtm1m3ts = "${libdir}/libSAL_MTM1M3TS.so"
FILES:${PN}-mtm1m3ts-dev = "${includedir}/lsst-libsal/MTM1M3TS/*"
FILES:${PN}-mtm1m3ts-staticdev = "${libdir}/libSAL_MTM1M3TS.a"

FILES:${PN}-mtmount = "${libdir}/libSAL_MTMount.so"
FILES:${PN}-mtmount-dev = "${includedir}/lsst-libsal/MTMount/*"
FILES:${PN}-mtmount-staticdev = "${libdir}/libSAL_MTMount.a"

FILES:${PN}-mtvms = "${libdir}/libSAL_MTVMS.so"
FILES:${PN}-mtvms-dev =+ "${includedir}/lsst-libsal/MTVMS/*"
FILES:${PN}-mtvms-staticdev = "${libdir}/libSAL_MTVMS.a"
