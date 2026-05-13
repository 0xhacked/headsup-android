-keepattributes *Annotation*
-keepattributes Signature
-keepattributes Exceptions

-keep class com.headsup.posture.PostureMonitorService { *; }
-keep class com.headsup.notification.PostureActionReceiver { *; }
-keep class com.headsup.boot.BootReceiver { *; }
-keep class com.headsup.workers.PostureKeepaliveWorker { *; }
