SUMMARY = "Tcl Standard Library"
HOMEPAGE = "https://www.tcl-lang.org/software/tcllib/"
LICENSE = "BSD-3-Clause"
LIC_FILES_CHKSUM = "file://license.terms;md5=cd6384c59b4fe836fe36ae633c3a1d22"

SRC_URI = "git://github.com/tcltk/tcllib;protocol=https;branch=main"
SRCREV = "2a63bf212cc6423efb7a39958596ae2a2333c266"

DEPENDS = "tcl-native"
RDEPENDS:${PN} = "tcl"

S = "${WORKDIR}/git"

do_install() {
    tclsh ${S}/installer.tcl \
        -pkg-path ${D}${libdir}/tcl${@d.getVar('TCL_VER') or '8.6'}/tcllib${PV} \
        -no-examples -no-html -no-nroff -no-apps -no-gui -no-wait
}

FILES:${PN} += "${libdir}/tcl*"

BBCLASSEXTEND = "native"
