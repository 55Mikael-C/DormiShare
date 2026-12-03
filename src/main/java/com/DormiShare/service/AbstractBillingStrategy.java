package com.DormiShare.service;

import com.DormiShare.model.DateRange;
import com.DormiShare.model.Room;
import com.DormiShare.model.Tenant;
import com.DormiShare.model.TenantBillShare;

import java.time.LocalDate;

/** Shared day-counting and helper code used by every concrete billing strategy. */
public abstract class AbstractBillingStrategy implements BillingStrategy {

    public static boolean isStaying(Tenant t, LocalDate d) {
        if (t.getMoveInDate() == null || d.isBefore(t.getMoveInDate())) return false;
        return t.getMoveOutDate() == null || !d.isAfter(t.getMoveOutDate());
    }

    public static boolean isAway(Tenant t, LocalDate d) {
        if (t.getAwayPeriods() == null) return false;
        for (DateRange r : t.getAwayPeriods()) {
            if (r.getStart() != null && r.getEnd() != null
                    && !d.isBefore(r.getStart()) && !d.isAfter(r.getEnd())) return true;
        }
        return false;
    }

    /** Days (inclusive) the tenant lived there within the window, ignoring away periods. */
    public static int stayDays(Tenant t, LocalDate start, LocalDate end) {
        int n = 0;
        for (LocalDate d = start; !d.isAfter(end); d = d.plusDays(1)) {
            if (isStaying(t, d)) n++;
        }
        return n;
    }

    /** Days the tenant lived there AND was not away. This is what utilities are split on. */
    public static int billableDays(Tenant t, LocalDate start, LocalDate end) {
        int n = 0;
        for (LocalDate d = start; !d.isAfter(end); d = d.plusDays(1)) {
            if (isStaying(t, d) && !isAway(t, d)) n++;
        }
        return n;
    }

    protected TenantBillShare newShare(Room room, Tenant t, int billableDays) {
        TenantBillShare s = new TenantBillShare();
        s.setTenantId(t.getId());
        s.setTenantName(t.getFullName());
        s.setRoomId(room.getId());
        s.setRoomName(room.getName());
        s.setBillableDays(billableDays);
        return s;
    }

    public static double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}