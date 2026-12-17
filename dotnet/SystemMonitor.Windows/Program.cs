using System.Diagnostics;
using System.Management;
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

internal sealed class MonitorForm : Form
{
    private readonly Label metrics = new()
    {
        Dock = DockStyle.Fill,
        Font = new System.Drawing.Font("Segoe UI", 12),
        Padding = new Padding(20)
    };
    private readonly PerformanceCounter? cpu;

    public MonitorForm()
    {
        Text = "System Monitor";
        Width = 620;
        Height = 420;
        BackColor = System.Drawing.Color.FromArgb(18, 23, 34);
        ForeColor = System.Drawing.Color.White;
        metrics.ForeColor = ForeColor;
        Controls.Add(metrics);
        try { cpu = new PerformanceCounter("Processor", "% Processor Time", "_Total"); }
        catch (InvalidOperationException) { cpu = null; }
        var timer = new System.Windows.Forms.Timer { Interval = 1500 };
        timer.Tick += (_, _) => RefreshMetrics();
        Shown += (_, _) => { cpu?.NextValue(); RefreshMetrics(); timer.Start(); };
        FormClosed += (_, _) => { timer.Stop(); cpu?.Dispose(); };
    }

    private void RefreshMetrics()
    {
        var total = ReadMemory("TotalVisibleMemorySize");
        var free = ReadMemory("FreePhysicalMemory");
        var cpuValue = cpu?.NextValue();
        metrics.Text = "SYSTEM MONITOR\n\n" +
            $"Windows: {Environment.OSVersion.VersionString}\n" +
            $"Arquitetura: {System.Runtime.InteropServices.RuntimeInformation.OSArchitecture}\n" +
            $"Processadores lógicos: {Environment.ProcessorCount}\n" +
            $"CPU total: {(cpuValue.HasValue ? cpuValue.Value.ToString("F1") + "%" : "Indisponível")}\n" +
            $"RAM física total: {FormatMemory(total)}\n" +
            $"RAM física em uso: {FormatMemory(Math.Max(0, total - free))}";
    }

    private static long ReadMemory(string property)
    {
        try
        {
            using var searcher = new ManagementObjectSearcher("SELECT " + property + " FROM Win32_OperatingSystem");
            foreach (ManagementObject item in searcher.Get())
                return Convert.ToInt64(item[property]) * 1024;
        }
        catch (ManagementException) { }
        return 0;
    }

    private static string FormatMemory(long bytes) =>
        bytes <= 0 ? "Indisponível" : (bytes / 1024d / 1024d / 1024d).ToString("F2") + " GB";
}
