package com.sxr.framemax.tweak;

public class Tweak {
    public final String id, label, desc, apply, rollback;
    public Tweak(String id, String label, String desc, String apply, String rollback) {
        this.id = id; this.label = label; this.desc = desc;
        this.apply = apply; this.rollback = rollback;
    }
}
