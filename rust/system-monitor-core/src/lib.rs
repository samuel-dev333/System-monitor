//! Rust-side ABI view and validation helpers for System Monitor.
//! The optional native-ffi feature exposes the shared C ABI without copying
//! the native implementation or inventing a second hardware data source.

use std::ffi::c_char;

pub const ABI_VERSION: u32 = 1;
pub const CPU_VALID: u32 = 0x0000_0001;

#[repr(C)]
#[derive(Clone, Copy)]
pub struct NativeSnapshot {
    pub struct_size: u32,
    pub abi_version: u32,
    pub total_memory_bytes: u64,
    pub available_memory_bytes: u64,
    pub uptime_ms: u64,
    pub logical_cpu_count: u32,
    pub cpu_usage_basis_points: u32,
    pub flags: u32,
    pub operating_system: [c_char; 24],
    pub architecture: [c_char; 16],
    pub kernel_release: [c_char; 64],
}

impl NativeSnapshot {
    pub fn empty() -> Self {
        // All fields are integer scalars or fixed-size C character arrays.
        unsafe { std::mem::zeroed() }
    }

    pub fn validate(&self) -> Result<(), &'static str> {
        if self.abi_version != ABI_VERSION {
            return Err("unsupported native ABI version");
        }
        if self.struct_size < std::mem::size_of::<Self>() as u32 {
            return Err("native snapshot structure is truncated");
        }
        if self.available_memory_bytes > self.total_memory_bytes {
            return Err("available memory exceeds total memory");
        }
        if self.cpu_usage_basis_points > 10_000 {
            return Err("CPU percentage is outside the valid range");
        }
        Ok(())
    }

    pub fn memory_used_bytes(&self) -> u64 {
        self.total_memory_bytes.saturating_sub(self.available_memory_bytes)
    }

    pub fn cpu_percent(&self) -> Option<f32> {
        (self.flags & CPU_VALID != 0)
            .then_some(self.cpu_usage_basis_points as f32 / 100.0)
    }
}

#[cfg(feature = "native-ffi")]
pub mod ffi {
    use super::NativeSnapshot;

    unsafe extern "C" {
        fn sm_get_snapshot(output: *mut NativeSnapshot, output_size: u32) -> i32;
    }

    /// Reads the shared read-only native system snapshot.
    ///
    /// # Safety
    /// The native library implementing sm_get_snapshot must be linked by the
    /// final application. The pointer and output size are supplied by this wrapper.
    pub fn read_snapshot() -> Result<NativeSnapshot, &'static str> {
        let mut snapshot = NativeSnapshot::empty();
        let result = unsafe {
            sm_get_snapshot(
                &mut snapshot,
                std::mem::size_of::<NativeSnapshot>() as u32,
            )
        };
        if result != 0 {
            return Err("native snapshot API returned an error");
        }
        snapshot.validate()?;
        Ok(snapshot)
    }
}

#[cfg(all(test, feature = "native-ffi"))]
#[no_mangle]
pub extern "C" fn sm_get_snapshot(output: *mut NativeSnapshot, output_size: u32) -> i32 {
    if output.is_null() || output_size < std::mem::size_of::<NativeSnapshot>() as u32 {
        return -1;
    }
    let mut snapshot = NativeSnapshot::empty();
    snapshot.struct_size = std::mem::size_of::<NativeSnapshot>() as u32;
    snapshot.abi_version = ABI_VERSION;
    snapshot.total_memory_bytes = 2_000;
    snapshot.available_memory_bytes = 750;
    snapshot.logical_cpu_count = 4;
    snapshot.cpu_usage_basis_points = 2_550;
    snapshot.flags = CPU_VALID;
    unsafe { *output = snapshot; }
    0
}

#[cfg(test)]
mod tests {
    use super::*;

    fn sample() -> NativeSnapshot {
        NativeSnapshot {
            struct_size: std::mem::size_of::<NativeSnapshot>() as u32,
            abi_version: ABI_VERSION,
            total_memory_bytes: 2_000,
            available_memory_bytes: 750,
            uptime_ms: 12_000,
            logical_cpu_count: 4,
            cpu_usage_basis_points: 2_550,
            flags: CPU_VALID,
            operating_system: [0; 24],
            architecture: [0; 16],
            kernel_release: [0; 64],
        }
    }

    #[test]
    fn validates_native_snapshot_and_formats_metrics() {
        let snapshot = sample();
        assert!(snapshot.validate().is_ok());
        assert_eq!(snapshot.memory_used_bytes(), 1_250);
        assert_eq!(snapshot.cpu_percent(), Some(25.5));
    }

    #[cfg(feature = "native-ffi")]
    #[test]
    fn ffi_reads_a_validated_c_abi_snapshot() {
        let snapshot = ffi::read_snapshot().expect("mock C ABI should return a valid snapshot");
        assert_eq!(snapshot.logical_cpu_count, 4);
        assert_eq!(snapshot.memory_used_bytes(), 1_250);
        assert_eq!(snapshot.cpu_percent(), Some(25.5));
    }

    #[test]
    fn rejects_invalid_abi_and_memory_bounds() {
        let mut snapshot = sample();
        snapshot.abi_version = 99;
        assert_eq!(snapshot.validate(), Err("unsupported native ABI version"));
        snapshot = sample();
        snapshot.available_memory_bytes = 3_000;
        assert_eq!(snapshot.validate(), Err("available memory exceeds total memory"));
    }
}
