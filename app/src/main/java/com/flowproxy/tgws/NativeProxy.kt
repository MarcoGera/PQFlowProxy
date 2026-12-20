package com.flowproxy.tgws

import com.sun.jna.Library
import com.sun.jna.Native
import com.sun.jna.Pointer

interface NativeLibrary : Library {
    companion object {
        val INSTANCE: NativeLibrary = Native.load("tgwsproxy", NativeLibrary::class.java)
    }

    fun StartProxy(host: String, port: Int, dcIps: String, secret: String, verbose: Int): Int
    fun StopProxy(): Int
    fun SetPoolSize(size: Int)
    fun SetBufferSizeKb(kb: Int)
    fun SetCfProxyCacheDir(cacheDir: String)
    fun SetCfProxyConfig(enabled: Int, priority: Int, userDomain: String)
    fun SetCfWorkerDomains(domains: String)
    fun SetFakeTlsDomain(domain: String)
    fun SetDisableSecure(v: Int)
    fun SetForceTestDc(v: Int)
    fun SetProxyProtocol(v: Int)
    fun GetSecretWithPrefix(): Pointer?
    fun GetStats(): Pointer?
    fun FreeString(p: Pointer)
}

object NativeProxy {
    fun start(host: String, port: Int, dcIps: String, secret: String, verbose: Int = 1): Int =
        NativeLibrary.INSTANCE.StartProxy(host, port, dcIps, secret, verbose)

    fun stop(): Int = NativeLibrary.INSTANCE.StopProxy()

    // Keep this identical to the known-good Android port: only the three
    // setters it actually uses. The native library has sensible defaults for
    // buffer size, worker domains, fake TLS, disable-secure and proxy protocol;
    // overriding them here can break the Cloudflare route.
    fun configure(
        poolSize: Int,
        cfEnabled: Boolean,
        cfDomain: String,
        cacheDir: String
    ) {
        NativeLibrary.INSTANCE.SetPoolSize(poolSize)
        NativeLibrary.INSTANCE.SetCfProxyCacheDir(cacheDir)
        NativeLibrary.INSTANCE.SetCfProxyConfig(if (cfEnabled) 1 else 0, 1, cfDomain)
    }

    fun stats(): String? {
        val ptr = NativeLibrary.INSTANCE.GetStats() ?: return null
        val result = ptr.getString(0)
        NativeLibrary.INSTANCE.FreeString(ptr)
        return result
    }

    fun secretWithPrefix(): String? {
        val ptr = NativeLibrary.INSTANCE.GetSecretWithPrefix() ?: return null
        val result = ptr.getString(0)
        NativeLibrary.INSTANCE.FreeString(ptr)
        return result
    }
}
