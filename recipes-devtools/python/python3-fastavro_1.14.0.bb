SUMMARY = "Fast Avro for Python"
HOMEPAGE = "https://github.com/fastavro/fastavro"
LICENSE = "MIT"
LIC_FILES_CHKSUM = "file://LICENSE;md5=42dc034c86697f9a03ede4438424b4c5"

PYPI_PACKAGE = "fastavro"
SRC_URI[sha256sum] = "4f613bc4d666ccc25b6568197f223ecab691016147ed3ac9b851bd75446f0e75"

inherit pypi python_setuptools_build_meta

DEPENDS += " \
    python3-cython-native \
"

RDEPENDS:${PN}:class-target += " \
    python3-core \
    python3-datetime \
    python3-io \
    python3-json \
"

BBCLASSEXTEND = "native"
