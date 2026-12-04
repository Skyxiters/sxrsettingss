package com.sxr.framemax.shizuku;
import com.sxr.framemax.IFrameMaxShell;


import android.os.RemoteException;
import java.io.BufferedReader;
import java.io.InputStreamReader;

public class ShellService extends IFrameMaxShell.Stub {

    @Override
    public String[] exec(String command) throws RemoteException {
        int code = -1;
        StringBuilder out = new StringBuilder();
        try {
            ProcessBuilder pb = new ProcessBuilder("sh", "-c", command);
            pb.redirectErrorStream(true);
            Process p = pb.start();
            BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()));
            String line;
            while ((line = r.readLine()) != null) {
                if (out.length() < 60000) out.append(line).append('\n');
            }
            code = p.waitFor();
            p.destroy();
        } catch (Exception e) {
            out.append("error: ").append(e.getMessage());
        }
        return new String[]{String.valueOf(code), out.toString()};
    }

    @Override
    public int getPid() {
        return android.os.Process.myPid();
    }

    @Override
    public int getUid() {
        return android.os.Process.myUid();
    }

    public static void main(String[] args) {
        ShizukuUserServiceRunner.serve(new ShellService());
    }
}
