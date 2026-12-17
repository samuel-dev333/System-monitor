const history = { cpu: [], ram: [] };

function updateBar(id, value) {
    document.getElementById(id).style.width =
        value === null ? "0%" : Math.max(0, Math.min(100, value)) + "%";
}

function drawChart(id, values) {
    const canvas = document.getElementById(id);
    const ctx = canvas.getContext("2d");
    const width = canvas.clientWidth;
    const height = canvas.clientHeight;
    const scale = window.devicePixelRatio || 1;

    canvas.width = width * scale;
    canvas.height = height * scale;
    ctx.scale(scale, scale);
    ctx.clearRect(0, 0, width, height);

    if (values.length < 2) return;

    ctx.beginPath();

    values.forEach((value, i) => {
        const x = i * width / 29;
        const y = height - (value / 100) * height;
        if (i === 0) ctx.moveTo(x, y);
        else ctx.lineTo(x, y);
    });

    ctx.strokeStyle = "#78a9e8";
    ctx.lineWidth = 2;
    ctx.stroke();
}

function display(id, value) {
    document.getElementById(id).textContent =
        value === null || value === undefined ? "Indisponível" : value;
}

async function refresh() {
    try {
        const response = await fetch("/api/system", {
            cache: "no-store"
        });

        if (!response.ok) throw new Error("API indisponível");

        const data = await response.json();

        display("cpu", data.cpu === null ? null : data.cpu + "%");
        display("ram", data.ram_percent === null ? null : data.ram_percent + "%");
        display("disk", data.disk_percent === null ? null : data.disk_percent + "%");
        const battery = data.battery;

        display(
            "battery",
            battery && battery.percentage !== null
                ? battery.percentage + "%"
                : null
        );

        display(
            "battery-status",
            battery ? "Estado: " + (battery.status || "Desconhecido") : "Estado: indisponível"
        );

        display(
            "battery-temperature",
            battery && battery.temperature !== null
                ? "Temperatura: " + battery.temperature + " °C"
                : "Temperatura: indisponível"
        );

        display(
            "battery-voltage",
            battery && battery.voltage !== null
                ? "Tensão: " + battery.voltage + " mV"
                : "Tensão: indisponível"
        );

        display("ram-detail",
            data.ram_used === null ? null :
            data.ram_used + " / " + data.ram_total + " GB");

        display("system", "Sistema: " + data.system + " " + data.release);
        display("architecture", "Arquitetura: " + data.architecture);
        display("cores", "Núcleos: " + data.cores);
        display("updated", "Atualizado: " + new Date().toLocaleTimeString());

        if (data.cpu !== null) {
            history.cpu.push(data.cpu);
            updateBar("cpu-bar", data.cpu);
        }

        if (data.ram_percent !== null) {
            history.ram.push(data.ram_percent);
            updateBar("ram-bar", data.ram_percent);
        }

        updateBar("disk-bar", data.disk_percent);

        history.cpu = history.cpu.slice(-30);
        history.ram = history.ram.slice(-30);

        drawChart("cpu-chart", history.cpu);
        drawChart("ram-chart", history.ram);

    } catch (error) {
        display("updated", "Erro: " + error.message);
    }
}

refresh();
setInterval(refresh, 2000);
