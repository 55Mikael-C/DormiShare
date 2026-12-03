package com.DormiShare.service;

import com.DormiShare.model.Location;
import com.DormiShare.model.Room;
import com.DormiShare.model.Tenant;
import com.DormiShare.model.TenantBillShare;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Case A: no sub-meter. The bill is prorated by billable tenant-days across the whole location. */
public class ProratedBillingStrategy extends AbstractBillingStrategy {

    @Override
    public List<TenantBillShare> allocate(Location loc, LocalDate start, LocalDate end, double totalBill,
                                          Map<String, Double> prev, Map<String, Double> curr) {
        List<TenantBillShare> shares = new ArrayList<>();
        int totalDays = 0;
        for (Room room : loc.getRooms()) {
            for (Tenant t : room.getTenants()) {
                if (stayDays(t, start, end) == 0) continue;
                TenantBillShare s = newShare(room, t, billableDays(t, start, end));
                shares.add(s);
                totalDays += s.getBillableDays();
            }
        }
        if (totalDays == 0)
            throw new IllegalStateException("No billable tenant-days in this period.");
        for (TenantBillShare s : shares) {
            s.setTotalBasisDays(totalDays);
            s.setAmountPeso((double) s.getBillableDays() / totalDays * totalBill);
        }
        return shares;
    }

    @Override
    public String getName() { return "Prorated by tenant-days"; }
}