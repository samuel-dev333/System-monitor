using System.Reflection;
using System.Runtime.InteropServices;
using System.Windows.Forms;

namespace SystemMonitor.Windows;

internal static class Program
{
    [STAThread]
    private static void Main()
    {
        ApplicationConfiguration.Initialize();
        Application.Run(new MonitorForm());
    }
}

[StructLayout(LayoutKind.Sequential, CharSet = CharSet.Ansi)]
internal struct NativeSnapshot
{
    public uint StructSize;
    public uint AbiVersion;
    public ulong TotalMemoryBytes;
    public ulong AvailableMemoryBytes;
    public ulong UptimeMilliseconds;
    public uint LogicalCpuCount;
    public uint CpuUsageBasisPoints;
    public uint Flags;
    [MarshalAs(UnmanagedType.ByValTStr, SizeConst = 24)] public string OperatingSystem = string.Empty;
    [MarshalAs(UnmanagedType.ByValTStr, SizeConst = 16)] public string Architecture = string.Empty;
    [MarshalAs(UnmanagedType.ByValTStr, SizeConst = 64)] public string KernelRelease = string.Empty;
}

internal static class NativeHardware
{
    private static readonly object ExtractLock = new();

    static NativeHardware()
    {
        NativeLibrary.SetDllImportResolver(typeof(NativeHardware).Assembly, ResolveNativeLibrary);
    }

    private static IntPtr ResolveNativeLibrary(string libraryName, Assembly assembly, DllImportSearchPath? searchPath)
    {
        if (!string.Equals(libraryName, "system_monitor_native", StringComparison.Ordinal))
            return IntPtr.Zero;

        lock (ExtractLock)
        {
            var directory = Path.Combine(Path.GetTempPath(), "SystemMonitor", RuntimeInformation.ProcessArchitecture.ToString());
            Directory.CreateDirectory(directory);
            var path = Path.Combine(directory, "system_monitor_native.dll");
            if (!File.Exists(path))
            {
                using var resource = assembly.GetManifestResourceStream("SystemMonitor.Native.system_monitor_native.dll")
                    ?? throw new DllNotFoundException("The native hardware library is not embedded in this executable.");
                using var output = new FileStream(path, FileMode.CreateNew, FileAccess.Write, FileShare.Read);
                resource.CopyTo(output);
            }
            return NativeLibrary.Load(path);
        }
    }

    [DllImport("system_monitor_native", EntryPoint = "sm_get_snapshot", CallingConvention = CallingConvention.Cdecl)]
    private static extern int GetSnapshot(out NativeSnapshot snapshot, uint outputSize);

    public static NativeSnapshot Read()
    {
        var size = (uint)Marshal.SizeOf<NativeSnapshot>();
        var result = GetSnapshot(out var snapshot, size);
        if (result != 0 || snapshot.AbiVersion != 1 || snapshot.StructSize != size)
            throw new InvalidOperationException($"Native hardware API failed (status {result}).");
        return snapshot;
    }
}

internal sealed class MonitorForm : Form
{
    private readonly Label metrics = new()
    {
        Dock = DockStyle.Fill,
        Font = new System.Drawing.Font("Segoe UI", 12),
        Padding = new Padding(20)
    };
    private readonly System.Windows.Forms.Timer timer = new() { Interval = 1000 };

    public MonitorForm()
    {
        Text = "System Monitor v0.6.3 · Native hardware";
        Width = 720;
        Height = 480;
        BackColor = System.Drawing.Color.FromArgb(18, 23, 34);
        ForeColor = System.Drawing.Color.White;
        metrics.ForeColor = ForeColor;
        Controls.Add(metrics);
        timer.Tick += (_, _) => RefreshMetrics();
        Shown += (_, _) => { RefreshMetrics(); timer.Start(); };
        FormClosed += (_, _) => timer.Stop();
    }

    private void RefreshMetrics()
    {
        try
        {
            var data = NativeHardware.Read();
            var used = data.TotalMemoryBytes >= data.AvailableMemoryBytes
                ? data.TotalMemoryBytes - data.AvailableMemoryBytes : 0UL;
            var cpu = (data.Flags & 1U) != 0
                ? $"{data.CpuUsageBasisPoints / 100.0:F2}%" : "Amostrando…";
            var uptime = TimeSpan.FromMilliseconds(data.UptimeMilliseconds);
            metrics.Text =
                "SYSTEM MONITOR v0.6.3 — NATIVE ABI\n\n" +
                $"Sistema: {data.OperatingSystem}\n" +
                $"Arquitetura: {data.Architecture}\n" +
                $"Kernel: {data.KernelRelease}\n" +
                $"CPU: {cpu}\n" +
                $"Núcleos lógicos: {data.LogicalCpuCount}\n" +
                $"RAM total: {FormatBytes(data.TotalMemoryBytes)}\n" +
                $"RAM em uso: {FormatBytes(used)}\n" +
                $"RAM disponível: {FormatBytes(data.AvailableMemoryBytes)}\n" +
                $"Tempo ligado: {(int)uptime.TotalDays} d {uptime.Hours} h {uptime.Minutes} min";
        }
        catch (DllNotFoundException)
        {
            timer.Stop();
            metrics.Text = "Biblioteca nativa system_monitor_native.dll não encontrada. A inicialização foi interrompida para não trocar silenciosamente para uma camada alternativa.";
        }
        catch (Exception error)
        {
            timer.Stop();
            metrics.Text = "Falha na API nativa de hardware:\n" + error.Message;
        }
    }

    private static string FormatBytes(ulong bytes) => $"{bytes / 1073741824.0:F2} GB";
}
