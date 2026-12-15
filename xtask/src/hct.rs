//! Minimal Material Color Utilities HCT (CAM16 hue/chroma + CIE L* tone) + WCAG contrast.

#[derive(Clone, Copy, Debug)]
pub struct Rgb {
    pub r: u8,
    pub g: u8,
    pub b: u8,
}

impl Rgb {
    pub fn from_hex(hex: &str) -> Result<Self, String> {
        let s = hex.trim().strip_prefix('#').ok_or_else(|| format!("invalid hex color: {hex}"))?;
        if s.len() != 6 {
            return Err(format!("expected 6-digit hex color: {hex}"));
        }
        let r = u8::from_str_radix(&s[0..2], 16).map_err(|e| e.to_string())?;
        let g = u8::from_str_radix(&s[2..4], 16).map_err(|e| e.to_string())?;
        let b = u8::from_str_radix(&s[4..6], 16).map_err(|e| e.to_string())?;
        Ok(Self { r, g, b })
    }

    pub fn to_hex(self) -> String {
        format!("#{:02x}{:02x}{:02x}", self.r, self.g, self.b)
    }
}

fn srgb_to_linear(c: u8) -> f64 {
    let v = (c as f64) / 255.0;
    if v <= 0.04045 {
        v / 12.92
    } else {
        ((v + 0.055) / 1.055).powf(2.4)
    }
}

fn linear_to_srgb(v: f64) -> u8 {
    let v = v.clamp(0.0, 1.0);
    let s = if v <= 0.0031308 {
        v * 12.92
    } else {
        1.055 * v.powf(1.0 / 2.4) - 0.055
    };
    (s * 255.0).round().clamp(0.0, 255.0) as u8
}

fn rgb_to_xyz(rgb: Rgb) -> [f64; 3] {
    let r = srgb_to_linear(rgb.r) * 100.0;
    let g = srgb_to_linear(rgb.g) * 100.0;
    let b = srgb_to_linear(rgb.b) * 100.0;
    [
        0.41233895 * r + 0.35762064 * g + 0.18051042 * b,
        0.2126 * r + 0.7152 * g + 0.0722 * b,
        0.01932141 * r + 0.11916382 * g + 0.95034478 * b,
    ]
}

fn xyz_to_rgb(xyz: [f64; 3]) -> Option<Rgb> {
    let [x, y, z] = [xyz[0] / 100.0, xyz[1] / 100.0, xyz[2] / 100.0];
    let r = 3.2406 * x - 1.5372 * y - 0.4986 * z;
    let g = -0.9689 * x + 1.8758 * y + 0.0415 * z;
    let b = 0.0557 * x - 0.2040 * y + 1.0570 * z;
    let eps = -0.0005;
    let max_eps = 1.0005;
    if r < eps || g < eps || b < eps || r > max_eps || g > max_eps || b > max_eps {
        return None;
    }
    Some(Rgb {
        r: linear_to_srgb(r),
        g: linear_to_srgb(g),
        b: linear_to_srgb(b),
    })
}

fn lab_f(t: f64) -> f64 {
    let e = 216.0 / 24389.0;
    let k = 24389.0 / 27.0;
    if t > e {
        t.cbrt()
    } else {
        (k * t + 16.0) / 116.0
    }
}

pub fn y_from_lstar(lstar: f64) -> f64 {
    let ke = 8.0;
    if lstar > ke {
        ((lstar + 16.0) / 116.0).powi(3) * 100.0
    } else {
        lstar / (24389.0 / 27.0) * 100.0
    }
}

pub fn lstar_from_y(y: f64) -> f64 {
    let fy = lab_f(y / 100.0);
    116.0 * fy - 16.0
}

/// Relative luminance (0..1) per WCAG 2.1.
pub fn relative_luminance(rgb: Rgb) -> f64 {
    0.2126 * srgb_to_linear(rgb.r) + 0.7152 * srgb_to_linear(rgb.g) + 0.0722 * srgb_to_linear(rgb.b)
}

/// WCAG contrast ratio (1.0 .. 21.0).
pub fn contrast_ratio(a: Rgb, b: Rgb) -> f64 {
    let la = relative_luminance(a);
    let lb = relative_luminance(b);
    let (hi, lo) = if la > lb { (la, lb) } else { (lb, la) };
    (hi + 0.05) / (lo + 0.05)
}

/// Simplified CAM16 Hue (deg) & Chroma from sRGB under D65 viewing conditions.
pub fn cam16_hc(rgb: Rgb) -> (f64, f64) {
    let [x, y, z] = rgb_to_xyz(rgb);
    let r_a = (400.0 * (0.401288 * x + 0.650173 * y - 0.051461 * z).max(0.0) / 100.0).powf(0.42);
    let g_a = (400.0 * (-0.250268 * x + 1.204414 * y + 0.045854 * z).max(0.0) / 100.0).powf(0.42);
    let b_a = (400.0 * (-0.002079 * x + 0.048952 * y + 0.953127 * z).max(0.0) / 100.0).powf(0.42);
    let a = r_a - 12.0 * g_a / 11.0 + b_a / 11.0;
    let b_comp = (r_a + g_a - 2.0 * b_a) / 9.0;
    let hue = b_comp.atan2(a).to_degrees().rem_euclid(360.0);
    let chroma = (a * a + b_comp * b_comp).sqrt() * 50.0;
    (hue, chroma)
}

/// Solve sRGB for target CAM16 hue (deg), chroma, and CIE L* tone (0..100).
pub fn hct_to_rgb(hue_deg: f64, target_chroma: f64, tone: f64) -> Rgb {
    let tone = tone.clamp(0.0, 100.0);
    if tone <= 0.0 {
        return Rgb { r: 0, g: 0, b: 0 };
    }
    if tone >= 100.0 {
        return Rgb { r: 255, g: 255, b: 255 };
    }
    let y = y_from_lstar(tone);
    // D65 white point
    let xn = 95.047;
    let zn = 108.883;
    let fy = lab_f(y / 100.0);
    let rad = hue_deg.to_radians();

    let try_chroma = |c: f64| -> Option<Rgb> {
        let a_star = c * rad.cos();
        let b_star = c * rad.sin();
        let fx = a_star / 500.0 + fy;
        let fz = fy - b_star / 200.0;
        let inv_f = |f: f64| -> f64 {
            let e = 216.0 / 24389.0;
            let k = 24389.0 / 27.0;
            if f.powi(3) > e {
                f.powi(3)
            } else {
                (116.0 * f - 16.0) / k
            }
        };
        let xyz = [inv_f(fx) * xn, y, inv_f(fz) * zn];
        xyz_to_rgb(xyz)
    };

    let mut lo = 0.0;
    let mut hi = target_chroma.max(0.0);
    let mut best = try_chroma(0.0).unwrap_or(Rgb {
        r: linear_to_srgb(y / 100.0),
        g: linear_to_srgb(y / 100.0),
        b: linear_to_srgb(y / 100.0),
    });
    for _ in 0..24 {
        let mid = (lo + hi) * 0.5;
        if let Some(rgb) = try_chroma(mid) {
            best = rgb;
            lo = mid;
        } else {
            hi = mid;
        }
    }
    best
}

pub fn tonal(hue: f64, chroma: f64, tone: f64) -> String {
    hct_to_rgb(hue, chroma, tone).to_hex()
}

pub fn hct_tone(rgb: Rgb) -> f64 {
    let xyz = rgb_to_xyz(rgb);
    lstar_from_y(xyz[1])
}
