package vn.tiktask.assistant

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*

data class Account(
    val id: Int,
    var label: String,
    var note: String = "",
    var adDone: Boolean = false,
    var searchDone: Boolean = false
)

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("tiktask_local", Context.MODE_PRIVATE) }
    private val accounts = mutableListOf<Account>()
    private var selectedId = 1
    private lateinit var root: LinearLayout
    private lateinit var summary: TextView
    private lateinit var accountList: LinearLayout
    private lateinit var taskPanel: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        loadData()
        if (accounts.isEmpty()) {
            for (i in 1..50) accounts.add(Account(i, "TikTok %02d".format(i)))
            saveData()
        }
        buildScreen()
        render()
    }

    private fun buildScreen() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(18))
            setBackgroundColor(0xFFF5F6FA.toInt())
        }
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        val title = TextView(this).apply {
            text = "TikTask Assistant"
            textSize = 25f
            setTypeface(null, Typeface.BOLD)
            setTextColor(0xFF172033.toInt())
        }
        content.addView(title)
        content.addView(TextView(this).apply {
            text = "Quản lý thủ công 50 tài khoản • Dữ liệu lưu trên thiết bị"
            textSize = 13f
            setTextColor(0xFF657086.toInt())
            setPadding(0, dp(5), 0, dp(14))
        })

        summary = TextView(this).apply {
            textSize = 15f
            setTextColor(0xFF172033.toInt())
            setPadding(dp(14), dp(14), dp(14), dp(14))
            setBackgroundColor(0xFFE5EEFF.toInt())
        }
        content.addView(summary, marginBottom(12))

        val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        actions.addView(makeButton("Mở TikTok") { openTikTok() }, LinearLayout.LayoutParams(0, dp(48), 1f))
        actions.addView(makeButton("Thêm tài khoản") { addAccount() }, LinearLayout.LayoutParams(0, dp(48), 1f).apply { leftMargin = dp(8) })
        content.addView(actions, marginBottom(16))

        sectionHeader(content, "Tài khoản")
        accountList = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        content.addView(accountList, marginBottom(16))

        sectionHeader(content, "Nhiệm vụ tài khoản đang chọn")
        taskPanel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(12), dp(14), dp(12))
            setBackgroundColor(0xFFFFFFFF.toInt())
        }
        content.addView(taskPanel, marginBottom(12))

        content.addView(makeButton("Xóa trạng thái nhiệm vụ tài khoản này") {
            selected()?.let {
                it.adDone = false
                it.searchDone = false
                saveData(); render()
            }
        })
        content.addView(TextView(this).apply {
            text = "Lưu ý: Ứng dụng không đăng nhập, không lưu mật khẩu và không tự xem quảng cáo/nhận thưởng. Bạn tự thao tác trong TikTok và đánh dấu sau khi kiểm tra kết quả."
            textSize = 12f
            setTextColor(0xFF657086.toInt())
            setPadding(0, dp(16), 0, dp(8))
        })
        setContentView(root)
    }

    private fun render() {
        val done = accounts.count { it.adDone && it.searchDone }
        summary.text = "Tổng tài khoản: ${accounts.size}/50     Hoàn tất cả 2 mục: $done"
        accountList.removeAllViews()
        accounts.forEach { account ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(10), dp(9), dp(8), dp(9))
                setBackgroundColor(if (account.id == selectedId) 0xFFE8F0FF.toInt() else 0xFFFFFFFF.toInt())
            }
            val info = TextView(this).apply {
                text = "${account.label}\n${if (account.adDone) "✓ Quảng cáo" else "○ Quảng cáo"}   ${if (account.searchDone) "✓ Tìm kiếm" else "○ Tìm kiếm"}"
                textSize = 14f
                setTextColor(0xFF202A3B.toInt())
            }
            row.addView(info, LinearLayout.LayoutParams(0, -2, 1f))
            row.addView(makeButton(if (account.id == selectedId) "Đang chọn" else "Chọn") {
                selectedId = account.id; render()
            })
            row.setOnClickListener { selectedId = account.id; render() }
            accountList.addView(row, marginBottom(5))
        }

        taskPanel.removeAllViews()
        val a = selected()
        if (a == null) {
            taskPanel.addView(TextView(this).apply { text = "Chưa có tài khoản." })
            return
        }
        taskPanel.addView(TextView(this).apply {
            text = "${a.label}  •  ${a.note}"
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            setTextColor(0xFF172033.toInt())
        })
        taskPanel.addView(taskCheck("Tôi đã tự thực hiện và kiểm tra nhiệm vụ xem quảng cáo", a.adDone) {
            a.adDone = it; saveData(); render()
        })
        taskPanel.addView(taskCheck("Tôi đã tự thực hiện và kiểm tra nhiệm vụ tìm kiếm", a.searchDone) {
            a.searchDone = it; saveData(); render()
        })
        taskPanel.addView(makeButton("Sửa tên / ghi chú") { editAccount(a) })
    }

    private fun taskCheck(label: String, checked: Boolean, change: (Boolean) -> Unit): View {
        return CheckBox(this).apply {
            text = label
            isChecked = checked
            setTextColor(0xFF202A3B.toInt())
            setOnCheckedChangeListener { _, value -> change(value) }
        }
    }

    private fun addAccount() {
        if (accounts.size >= 50) {
            toast("Đã đạt giới hạn 50 tài khoản."); return
        }
        val next = (1..50).firstOrNull { n -> accounts.none { it.id == n } } ?: return
        val input = EditText(this).apply { setText("TikTok %02d".format(next)); hint = "Tên gợi nhớ" }
        AlertDialog.Builder(this).setTitle("Thêm tài khoản")
            .setView(input)
            .setPositiveButton("Lưu") { _, _ ->
                accounts.add(Account(next, input.text.toString().trim().ifBlank { "TikTok %02d".format(next) }))
                selectedId = next; saveData(); render()
            }.setNegativeButton("Hủy", null).show()
    }

    private fun editAccount(a: Account) {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), 0, dp(20), 0) }
        val name = EditText(this).apply { setText(a.label); hint = "Tên gợi nhớ" }
        val note = EditText(this).apply { setText(a.note); hint = "Ghi chú (không nhập mật khẩu)" }
        box.addView(name); box.addView(note)
        AlertDialog.Builder(this).setTitle("Thông tin tài khoản").setView(box)
            .setPositiveButton("Lưu") { _, _ ->
                a.label = name.text.toString().trim().ifBlank { a.label }
                a.note = note.text.toString().trim()
                saveData(); render()
            }.setNegativeButton("Hủy", null)
            .setNeutralButton("Xóa tài khoản") { _, _ ->
                accounts.remove(a); selectedId = accounts.firstOrNull()?.id ?: 1
                saveData(); render()
            }.show()
    }

    private fun openTikTok() {
        val launch = packageManager.getLaunchIntentForPackage("com.zhiliaoapp.musically")
        if (launch != null) startActivity(launch)
        else {
            try { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=com.zhiliaoapp.musically"))) }
            catch (_: Exception) { toast("Không tìm thấy TikTok trên thiết bị.") }
        }
    }

    private fun selected() = accounts.firstOrNull { it.id == selectedId }

    private fun saveData() {
        val arr = org.json.JSONArray()
        accounts.forEach { a ->
            arr.put(org.json.JSONObject().put("id", a.id).put("label", a.label).put("note", a.note)
                .put("adDone", a.adDone).put("searchDone", a.searchDone))
        }
        prefs.edit().putString("accounts", arr.toString()).putInt("selected", selectedId).apply()
    }

    private fun loadData() {
        selectedId = prefs.getInt("selected", 1)
        val raw = prefs.getString("accounts", null) ?: return
        try {
            val arr = org.json.JSONArray(raw)
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                accounts.add(Account(o.getInt("id"), o.getString("label"), o.optString("note"),
                    o.optBoolean("adDone"), o.optBoolean("searchDone")))
            }
        } catch (_: Exception) { accounts.clear() }
    }

    private fun sectionHeader(parent: LinearLayout, value: String) {
        parent.addView(TextView(this).apply {
            text = value; textSize = 18f; setTypeface(null, Typeface.BOLD)
            setTextColor(0xFF172033.toInt()); setPadding(0, dp(4), 0, dp(8))
        })
    }

    private fun makeButton(label: String, action: () -> Unit) = Button(this).apply {
        text = label; textSize = 12f; isAllCaps = false
        setOnClickListener { action() }
    }

    private fun marginBottom(bottom: Int) = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(bottom) }
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}
