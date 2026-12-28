SUMMARY = "LSST's ts_sal infrastructure (${CSC_NAME})"
HOMEPAGE = "https://ts-xml.lsst.io"
DESCRIPTION = "Provides tools to generate bindings from XML interface files for ${CSC_NAME}."
LICENSE = "GPL-3.0-or-later"
LIC_FILES_CHKSUM = "file://LICENSE;md5=1ebbd3e34237af26da5dc08a4e440464"

require recipes-lsst/lsst-libsal/ts-xml-version.inc

SRC_URI = "git://github.com/lsst-ts/ts_xml;protocol=https;branch=main"

S = "${WORKDIR}/git"

inherit python3native pkgconfig

DEPENDS += "lsst-sal lsst-xml-native tcl-native tcllib-native avro-c++ avro-c++-native librdkafka libschemaregistry"
DEPENDS += "abseil-cpp bzip2 curl cyrus-sasl libcpr lz4 openssl snappy zlib zstd"

CSC_NAME ?= ""
CSC_LOWER = "${@d.getVar('CSC_NAME').lower()}"

python () {
    if not d.getVar("CSC_NAME"):
        bb.fatal("CSC_NAME must be set by recipes inheriting lsst-sal-csc.")
}

LSST_SDK_INSTALL = "${STAGING_DIR_HOST}/opt/lsst/tssw/ts_sal"
LSST_SAL_PREFIX = "${WORKDIR}/build"

# Compile .so from objects
B = "${LSST_SAL_PREFIX}"

do_compile() {
    export LSST_SDK_INSTALL="${LSST_SDK_INSTALL}"
    export LSST_SAL_PREFIX="${LSST_SAL_PREFIX}"

    mkdir -p "${LSST_SAL_PREFIX}"

    . "${LSST_SDK_INSTALL}/setupKafka.env"

    export SAL_WORK_DIR="${LSST_SAL_PREFIX}"
    export TS_XML_DIR="${S}"
    export LSST_KAFKA_IP="127.0.0.1"
    export LSST_SCHEMA_REGISTRY_URL="https://127.0.0.1/schema-registry"
    export LSST_KAFKA_HOST="localhost"
    export LSST_KAFKA_BROKER_PORT="9094"
    export LSST_KAFKA_PREFIX="test"

    export TCLLIBPATH="${STAGING_DIR_HOST}/usr/lib/tcl8.6/tcllib2.0"
    export MAKEFLAGS="${PARALLEL_MAKE}"

    salgeneratorKafka generate verbose cpp "${CSC_NAME}"

    ${CXX} ${CXXFLAGS} -shared ${LDFLAGS} \
        "${LSST_SAL_PREFIX}/${CSC_NAME}/cpp/src/.obj/SAL_${CSC_NAME}.o" \
        -o "${LSST_SAL_PREFIX}/lib/libSAL_${CSC_NAME}.so"
}

do_install() {
    install -d "${D}${libdir}"
    install -m 0644 "${LSST_SAL_PREFIX}/lib/libSAL_${CSC_NAME}.a" "${D}${libdir}/"
    install -m 0755 "${LSST_SAL_PREFIX}/lib/libSAL_${CSC_NAME}.so" "${D}${libdir}/"

    install -d "${D}${includedir}/lsst-libsal/${CSC_NAME}"
    install -m 0644 "${LSST_SAL_PREFIX}/${CSC_NAME}/cpp/src/"*.h "${D}${includedir}/lsst-libsal/${CSC_NAME}/"
    install -m 0644 "${LSST_SAL_PREFIX}/${CSC_NAME}/cpp/src/"*.hh "${D}${includedir}/lsst-libsal/${CSC_NAME}/"

    install -m 0644 "${LSST_SAL_PREFIX}/"*.h "${D}${includedir}/lsst-libsal/"

    install -d "${D}${datadir}/lsst-libsal/avro-templates/${CSC_NAME}"
    install -m 0644 "${LSST_SAL_PREFIX}/avro-templates/${CSC_NAME}/"*.json "${D}${datadir}/lsst-libsal/avro-templates/${CSC_NAME}"
}

FILES:${PN} = " \
    ${libdir}/libSAL_${CSC_NAME}.so \
    ${datadir}/lsst-libsal/avro-templates/${CSC_NAME}/*.json \
"
FILES:${PN}-dev = " \
    ${includedir}/lsst-libsal/${CSC_NAME}/* \
    ${includedir}/lsst-libsal/*.h \
"
FILES:${PN}-staticdev = "${libdir}/libSAL_${CSC_NAME}.a"
