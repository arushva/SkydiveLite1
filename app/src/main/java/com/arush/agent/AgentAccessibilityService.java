package com.arush.agent;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.*;
import android.view.*;
import android.os.Bundle;
import android.graphics.Path;
import java.util.*;

public class AgentAccessibilityService extends AccessibilityService {
    public static AgentAccessibilityService instance;
    @Override public void onServiceConnected() { instance = this; }
    @Override public void onAccessibilityEvent(AccessibilityEvent e) {}
    @Override public void onInterrupt() {}
    @Override public void onDestroy() { if (instance == this) instance = null; super.onDestroy(); }

    public boolean tapText(String text) {
        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) return false;
        List<AccessibilityNodeInfo> found = root.findAccessibilityNodeInfosByText(text);
        for (AccessibilityNodeInfo n : found) {
            if (n.isClickable()) return n.performAction(AccessibilityNodeInfo.ACTION_CLICK);
            AccessibilityNodeInfo p = n.getParent();
            while (p != null) {
                if (p.isClickable()) return p.performAction(AccessibilityNodeInfo.ACTION_CLICK);
                p = p.getParent();
            }
        }
        return false;
    }
    public boolean typeText(String value) {
        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) return false;
        return typeInto(root, value);
    }
    private boolean typeInto(AccessibilityNodeInfo n, String value) {
        if (n.isFocused() && (n.isEditable() || n.getClassName().toString().contains("EditText"))) {
            Bundle b = new Bundle(); b.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, value);
            return n.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, b);
        }
        for (int i=0; i<n.getChildCount(); i++) {
            AccessibilityNodeInfo c=n.getChild(i);
            if (c != null && typeInto(c,value)) return true;
        }
        return false;
    }
    public boolean scroll(boolean up) {
        AccessibilityNodeInfo root=getRootInActiveWindow();
        if(root==null) return false;
        return scrollNode(root, up);
    }
    private boolean scrollNode(AccessibilityNodeInfo n, boolean up) {
        if(n.isScrollable()) return n.performAction(up ? AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD : AccessibilityNodeInfo.ACTION_SCROLL_FORWARD);
        for(int i=0;i<n.getChildCount();i++) {
            AccessibilityNodeInfo c=n.getChild(i);
            if(c!=null && scrollNode(c,up)) return true;
        }
        return false;
    }
}
