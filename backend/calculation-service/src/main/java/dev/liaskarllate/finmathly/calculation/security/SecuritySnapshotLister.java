package dev.liaskarllate.finmathly.calculation.security;

import java.util.List;

public interface SecuritySnapshotLister {

    /** Returns the latest security snapshot held of every security, in no order. */
    List<SecuritySnapshot> findAll();
}
