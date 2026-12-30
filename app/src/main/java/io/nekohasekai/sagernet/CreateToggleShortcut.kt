package io.nekohasekai.sagernet

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat

/** Membuat pintasan sakelar VPN saat diminta launcher; tidak pernah menyalakan/mematikan VPN sendiri. */
class CreateToggleShortcut : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setResult(
            RESULT_OK,
            ShortcutManagerCompat.createShortcutResultIntent(
                this,
                ShortcutInfoCompat.Builder(this, "toggle")
                    .setIntent(
                        Intent(
                            this,
                            QuickToggleShortcut::class.java,
                        ).setAction(Intent.ACTION_MAIN),
                    )
                    .setIcon(
                        IconCompat.createWithResource(
                            this,
                            R.drawable.ic_qu_shadowsocks_launcher,
                        ),
                    )
                    .setShortLabel(getString(R.string.quick_toggle))
                    .build(),
            ),
        )
        finish()
    }
}
