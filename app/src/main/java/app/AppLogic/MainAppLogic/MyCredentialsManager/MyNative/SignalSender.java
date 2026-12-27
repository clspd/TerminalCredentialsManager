package app.AppLogic.MainAppLogic.MyCredentialsManager.MyNative;

public class SignalSender {
    public static native int SendSignal(int pid, int sig);
}
