//! Allocation-free audio level and noise-floor analysis primitives.
//! This crate does not perform noise suppression or classify sound events.

#[derive(Debug, Clone, Copy, PartialEq)]
pub struct Metrics {
    pub peak: f32,
    pub rms: f32,
    pub rms_dbfs: f32,
    pub peak_dbfs: f32,
}

fn dbfs(v: f32) -> f32 {
    if !v.is_finite() || v <= 1.0e-9 { -180.0 } else { 20.0 * v.log10() }
}

/// Measures peak and RMS for one channel. Input is expected to be normalized Float PCM.
pub fn measure(samples: &[f32]) -> Metrics {
    if samples.is_empty() {
        return Metrics { peak: 0.0, rms: 0.0, rms_dbfs: -180.0, peak_dbfs: -180.0 };
    }
    let mut peak = 0.0_f32;
    let mut sum_sq = 0.0_f64;
    for &sample in samples {
        let x = if sample.is_finite() { sample } else { 0.0 };
        let a = x.abs();
        if a > peak { peak = a; }
        sum_sq += (x as f64) * (x as f64);
    }
    let rms = (sum_sq / samples.len() as f64).sqrt() as f32;
    Metrics { peak, rms, rms_dbfs: dbfs(rms), peak_dbfs: dbfs(peak) }
}

/// Estimates a conservative noise floor from the 20th percentile of non-overlapping
/// block RMS values. Use only during a known quiet/calibration interval.
pub fn estimate_noise_floor_dbfs(samples: &[f32], block_len: usize) -> f32 {
    if block_len == 0 || samples.len() < block_len { return -180.0; }
    let mut levels: Vec<f32> = samples.chunks_exact(block_len)
        .map(|block| measure(block).rms_dbfs)
        .collect();
    levels.sort_by(|a, b| a.total_cmp(b));
    let index = ((levels.len() - 1) as f32 * 0.20).floor() as usize;
    levels[index]
}

#[no_mangle]
pub unsafe extern "C" fn ambient_measure_f32(
    samples: *const f32, len: usize, out_peak: *mut f32, out_rms: *mut f32,
    out_peak_dbfs: *mut f32, out_rms_dbfs: *mut f32,
) -> bool {
    if samples.is_null() || out_peak.is_null() || out_rms.is_null()
        || out_peak_dbfs.is_null() || out_rms_dbfs.is_null() { return false; }
    let m = measure(std::slice::from_raw_parts(samples, len));
    *out_peak = m.peak;
    *out_rms = m.rms;
    *out_peak_dbfs = m.peak_dbfs;
    *out_rms_dbfs = m.rms_dbfs;
    true
}

#[cfg(test)]
mod tests {
    use super::*;
    #[test]
    fn silence_is_minus_180_dbfs() {
        let m = measure(&[0.0; 128]);
        assert_eq!(m.peak_dbfs, -180.0);
        assert_eq!(m.rms_dbfs, -180.0);
    }
    #[test]
    fn computes_peak_and_rms() {
        let m = measure(&[1.0, -1.0, 0.0, 0.0]);
        assert_eq!(m.peak, 1.0);
        assert!((m.rms - 0.70710677).abs() < 1.0e-5);
        assert_eq!(m.peak_dbfs, 0.0);
    }
    #[test]
    fn ignores_non_finite_samples() {
        let m = measure(&[f32::NAN, f32::INFINITY, 0.5]);
        assert_eq!(m.peak, 0.5);
    }
    #[test]
    fn estimates_quiet_percentile() {
        let mut x = vec![0.01; 100];
        x.extend(vec![0.5; 100]);
        let floor = estimate_noise_floor_dbfs(&x, 100);
        assert!((floor - (-40.0)).abs() < 0.1);
    }
}
