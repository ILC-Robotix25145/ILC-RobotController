import re
from pathlib import Path
import numpy as np
import matplotlib.pyplot as plt

ROOT = Path(__file__).resolve().parent.parent
TURRET_CONFIG = ROOT / "TeamCode" / "src" / "main" / "java" / "org" / "firstinspires" / "ftc" / "teamcode" / "Util" / "TurretConfig.java"
OUT_PNG = ROOT / "doc" / "shoot_fit.png"


def load_shoot_table():
    text = TURRET_CONFIG.read_text(encoding="utf-8")
    match = re.search(r"SHOOT_TABLE\s*=\s*\{(.*?)\};", text, re.S)
    if not match:
        raise RuntimeError("Could not find SHOOT_TABLE in TurretConfig.java")
    rows = re.findall(r"\{([0-9.\-,\s]+)\}", match.group(1))
    data = []
    for r in rows:
        vals = [float(x.strip()) for x in r.split(",") if x.strip()]
        if len(vals) == 5:
            data.append(vals)
    return np.array(data)


def fit_metrics(xs, ys, coeffs):
    preds = np.polyval(coeffs, xs)
    ss_res = np.sum((ys - preds) ** 2)
    ss_tot = np.sum((ys - ys.mean()) ** 2)
    r2 = 1.0 - ss_res / ss_tot if ss_tot > 0 else 1.0
    rmse = float(np.sqrt(np.mean((ys - preds) ** 2)))
    return r2, rmse


def ascii_plot(xs, ys, coeffs, title, y_fmt):
    width, height = 56, 14
    x_min, x_max = xs.min() - 0.5, xs.max() + 0.5
    x_grid = np.linspace(x_min, x_max, width)
    y_fit_all = np.polyval(coeffs, x_grid)
    y_min = min(ys.min(), y_fit_all.min())
    y_max = max(ys.max(), y_fit_all.max())
    pad = (y_max - y_min) * 0.1 or 1.0
    y_min -= pad
    y_max += pad

    grid = [[" " for _ in range(width)] for _ in range(height)]

    for col in range(width):
        y_val = y_fit_all[col]
        row = int(round((y_max - y_val) / (y_max - y_min) * (height - 1)))
        if 0 <= row < height:
            grid[row][col] = "-"

    for x_val, y_val in zip(xs, ys):
        col = int(round((x_val - x_min) / (x_max - x_min) * (width - 1)))
        row = int(round((y_max - y_val) / (y_max - y_min) * (height - 1)))
        if 0 <= row < height and 0 <= col < width:
            grid[row][col] = "*"

    r2, rmse = fit_metrics(xs, ys, coeffs)
    print(f"\n=== {title} (Poly deg 3 | R2={r2:.4f} | RMSE={rmse:{y_fmt}}) ===")
    print("(* = data point, - = cubic polynomial best-fit curve)")
    for r in range(height):
        y_tick = y_max - (r / (height - 1)) * (y_max - y_min)
        print(f"{format(y_tick, y_fmt):>8} |{''.join(grid[r])}|")
    print(f"{'':>8} +{'-' * width}+")
    print(f"{'':>9}{x_min:<10.2f}{'Distance':^{width - 20}}{x_max:>10.2f}")


def main():
    data = load_shoot_table()
    dist = data[:, 0]
    hood = data[:, 3]
    rpm = data[:, 4]

    deg = min(3, len(dist) - 1)
    c_rpm = np.polyfit(dist, rpm, deg)
    c_hood = np.polyfit(dist, hood, deg)

    print("SHOOT_TABLE (dist, x, y, hood, rpm):")
    for d, x, y, h, r in data:
        print(f"  dist={d:6.2f} | x={x:6.2f} | y={y:6.2f} | hood={h:.3f} | rpm={r:5.0f}")

    ascii_plot(dist, rpm, c_rpm, "Flywheel RPM vs Distance", ".0f")
    ascii_plot(dist, hood, c_hood, "Hood Angle vs Distance", ".3f")

    r2_r, rmse_r = fit_metrics(dist, rpm, c_rpm)
    r2_h, rmse_h = fit_metrics(dist, hood, c_hood)

    fig, (ax1, ax2) = plt.subplots(1, 2, figsize=(11, 4.5))
    x_line = np.linspace(dist.min(), dist.max(), 200)

    ax1.scatter(dist, rpm, color="#2563eb", zorder=3, label="Data points")
    ax1.plot(x_line, np.polyval(c_rpm, x_line), color="#dc2626", linewidth=2,
             label=f"Poly deg {deg} (R²={r2_r:.3f}, RMSE={rmse_r:.1f})")
    ax1.set_title("Flywheel RPM vs Distance (Cubic Fit)")
    ax1.set_xlabel("Distance to Hive")
    ax1.set_ylabel("RPM")
    ax1.grid(True, linestyle="--", alpha=0.4)
    ax1.legend()

    ax2.scatter(dist, hood, color="#059669", zorder=3, label="Data points")
    ax2.plot(x_line, np.polyval(c_hood, x_line), color="#dc2626", linewidth=2,
             label=f"Poly deg {deg} (R²={r2_h:.3f}, RMSE={rmse_h:.4f})")
    ax2.set_title("Hood Position vs Distance (Cubic Fit)")
    ax2.set_xlabel("Distance to Hive")
    ax2.set_ylabel("Hood Position")
    ax2.grid(True, linestyle="--", alpha=0.4)
    ax2.legend()

    OUT_PNG.parent.mkdir(parents=True, exist_ok=True)
    plt.tight_layout()
    plt.savefig(OUT_PNG, dpi=150)
    print(f"\nSaved chart to: {OUT_PNG}")


if __name__ == "__main__":
    main()
