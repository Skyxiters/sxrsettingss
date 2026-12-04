package com.sxr.framemax;
interface IFrameMaxShell {
    String[] exec(String command);
    int getPid();
    int getUid();
}
