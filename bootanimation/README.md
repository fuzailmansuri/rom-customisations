# Boot animation

`bootanimation.zip` is the standard Android format (1080x2392, 60 fps), so any newer ROM can use it as it is. `preview.gif` shows it.

**Build it into a ROM:** copy `bootanimation.zip` into your device tree's `bootanimation/` folder and add this to `device.mk`:

```make
PRODUCT_COPY_FILES += \
    $(LOCAL_PATH)/bootanimation/bootanimation.zip:$(TARGET_COPY_OUT_PRODUCT)/media/bootanimation.zip
```

If that ROM already installs a boot animation to the same place, remove its line first.

Don't re-compress the zip: Android only plays it when its files are stored uncompressed.
