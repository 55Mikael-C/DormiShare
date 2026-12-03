package com.DormiShare.service;

import com.DormiShare.model.Location;
import com.DormiShare.model.TenantBillShare;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * One way of dividing a utility bill among tenants.
 * BillingCalculatorService picks an implementation at runtime and calls it
 * through this interface without knowing which one it got.
 */
public interface BillingStrategy {

    /**
     * Returns each tenant's raw (unrounded) share of the bill.
     * prev/curr are roomId -> meter reading and may be ignored by strategies that don't use them.
     */
    List<TenantBillShare> allocate(Location loc, LocalDate start, LocalDate end, double totalBill,
                                   Map<String, Double> prev, Map<String, Double> curr);

    /** Short name shown in logs or the UI, e.g. "Prorated by tenant-days". */
    String getName();
}