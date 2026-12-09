use std::time::Duration;

pub const LATENCY: Duration = Duration::ZERO;

#[derive(Clone, Debug, PartialEq)]
pub struct Speaker {
    pub id: String,
    pub name: String,
}

pub fn set_allowed(_: bool) {}

pub fn discover() {}

pub fn speakers() -> Vec<Speaker> {
    Vec::new()
}

pub fn describe(_: &anyhow::Error) -> String {
    "Chromecast is unavailable on Android.".to_owned()
}

pub struct Session;

impl Session {
    pub fn connect(_: &Speaker) -> anyhow::Result<Self> {
        anyhow::bail!("Chromecast is unavailable on Android")
    }

    pub fn volume(&self) -> Option<f32> {
        None
    }

    pub fn play<S>(self, _: S, _: bool, _: impl Fn() + Send + 'static) -> anyhow::Result<Stream>
    where
        S: rodio::Source + Send + 'static,
    {
        anyhow::bail!("Chromecast is unavailable on Android")
    }
}

pub struct Stream;

impl Stream {
    pub fn flush(&self) {}

    pub fn wait_for_track(&self) {}

    pub fn track_ready(&self) {}

    pub fn set_volume(&self, _: f32) {}
}
