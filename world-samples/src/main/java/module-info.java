module org.dynamisengine.worldengine.samples {
    requires transitive org.dynamisengine.worldengine.runtime;
    requires org.dynamisengine.core;
    requires org.dynamisengine.session.core;
    requires org.dynamisengine.scenegraph.core;
    requires org.dynamisengine.window.api;
    requires org.dynamisengine.window.test;
    requires org.dynamisengine.vectrix;
    requires transitive org.dynamisengine.content.api;
    requires transitive org.dynamisengine.meshforge;
    requires org.dynamisengine.content.core;
    requires org.dynamisengine.content.runtime;
    requires org.dynamisengine.input.api;
    requires org.dynamisengine.input.core;
    requires org.dynamisengine.input.runtime;

    exports org.dynamisengine.worldengine.samples;
    exports org.dynamisengine.worldengine.samples.codecs;
    exports org.dynamisengine.worldengine.samples.content;
    exports org.dynamisengine.worldengine.samples.content.upload;
    exports org.dynamisengine.worldengine.samples.input;
    exports org.dynamisengine.worldengine.samples.window;
}
