SUMMARY = "LSST's ts_xml package to compile XML into IDL"
HOMEPAGE = "https://ts-xml.lsst.io"
DESCRIPTION = "Provides tools to generate binding from XML interface files."
LICENSE = "GPL-3.0-or-later"
LIC_FILES_CHKSUM = "file://LICENSE;md5=1ebbd3e34237af26da5dc08a4e440464"

PYPI_PACKAGE = "ts-xml"
SRC_URI = "git://github.com/lsst-ts/ts_xml;protocol=https;branch=main \
    file://0001-remove-astropy.patch"
SRCREV = "9a21ee2e11dba18b358e2371fdc44af1e633092a"

S = "${WORKDIR}/git"

inherit python_setuptools_build_meta

DEPENDS += "python3-setuptools-scm-native"

RDEPENDS:${PN} += " \
    python3-lxml \
    python3-fastavro \
"

BBCLASSEXTEND = "native"
