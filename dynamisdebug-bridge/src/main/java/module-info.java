module org.dynamisengine.debug.bridge {
    requires org.dynamisengine.debug.api;
    requires org.dynamisengine.debug.core;
    requires org.dynamisengine.debug.draw;
    requires org.dynamisengine.core;
    requires dynamis.event;

    // Layer 2 subsystem telemetry sources
    requires org.dynamisengine.collision;
    requires org.dynamisengine.gpu.api;
    requires org.dynamisengine.animis.runtime;
    requires org.dynamisengine.animis;

    // Layer 3 subsystem telemetry sources
    requires org.dynamisengine.ecs.api;

    // Layer 4 subsystem telemetry sources
    requires org.dynamisengine.audio.dsp;
    requires org.dynamisengine.terrain.api;
    requires org.dynamisengine.vfx.api;
    requires org.dynamisengine.sky.api;

    // Layer 5 subsystem telemetry sources
    requires org.dynamisengine.physics.api;

    // Layer 6 subsystem telemetry sources
    requires org.dynamisengine.input.core;
    requires org.dynamisengine.ui.debug;

    exports org.dynamisengine.debug.bridge;
    exports org.dynamisengine.debug.bridge.event;
    exports org.dynamisengine.debug.bridge.adapter;
    exports org.dynamisengine.debug.bridge.overlay;
    exports org.dynamisengine.debug.bridge.draw;
}
