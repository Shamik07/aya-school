package com.google.firebase.appindexing.builders;

import com.google.firebase.appindexing.Action;

public final class Actions {
    private static final Action NOOP_ACTION = new Action() {};

    private Actions() {
    }

    public static Action newView(String objectName, String objectUrl) {
        return NOOP_ACTION;
    }
}
