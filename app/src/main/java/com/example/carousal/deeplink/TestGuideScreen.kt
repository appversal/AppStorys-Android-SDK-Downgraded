package com.example.carousal.deeplink

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.carousal.App

// Test Guide: what to set on the dashboard, what to expect, and buttons that fire the
// host/SDK side of each case. Demo-app only. A CTA tap is the only thing that exercises
// the SDK's own redirect handling, so those cases are steps, not buttons.
// Logcat tag DeepLinkTest: "[guide]" = fired by a button here (host check), "[sdk]" = a real campaign tap.

private sealed interface GuideAction {
    val label: String
}

private data class OpenLink(override val label: String, val link: String) : GuideAction
private data class OpenKeyValue(override val label: String, val key: String, val params: Map<String, Any?>) : GuideAction
private data class FireEvent(override val label: String, val event: String, val props: Map<String, Any> = emptyMap()) : GuideAction

private data class GuideCase(
    val title: String,
    val dashboard: String,
    val expect: String,
    val actions: List<GuideAction> = emptyList(),
)

private val redirects = listOf(
    GuideCase(
        "URL / Deep Link",
        "Redirect to = URL / Deep Link. Try https://example.com, then appstorys://demo/product/4 and appstorys://demo/offers?code=DIWALI50.",
        "A web link opens the browser and the host is never called. appstorys://demo/... reaches the host: logcat \"[sdk] '<link>' -> product/4\", Product #4 opens. \"clicked\" is sent either way.",
        listOf(
            OpenLink("Host: appstorys://demo/product/4", "appstorys://demo/product/4"),
            OpenLink("Host: appstorys://demo/offers?code=DIWALI50", "appstorys://demo/offers?code=DIWALI50"),
            OpenLink("Host: appstorys://demo/profile (login first)", "appstorys://demo/profile"),
            OpenLink("Host: unknown link (must say unhandled)", "appstorys://demo/nowhere"),
        )
    ),
    GuideCase(
        "Page Name",
        "Redirect to = Page Name. Enter one of this app's screen names: Home Screen Kotlin, Cashbook Tab, Bills Tab, Items Tab.",
        "The host gets the name as typed: logcat \"[sdk] 'Bills Tab' -> pay?tab=bills\". Names the host doesn't know show \"Unhandled link\".",
        listOf(
            OpenLink("Host: Home Screen Kotlin", "Home Screen Kotlin"),
            OpenLink("Host: Bills Tab", "Bills Tab"),
            OpenLink("Host: Items Tab", "Items Tab"),
        )
    ),
    GuideCase(
        "Custom Key-Value Pair",
        "Redirect to = Custom Key-Value Pair. Key = the screen (product or offers), value = a JSON object: {\"id\":\"4\"} or {\"code\":\"DIWALI50\"}. A plain value (not JSON) on a banner or widget arrives as the raw text \"key:value\" and the host can't route it; modals build the JSON themselves.",
        "The host gets (key, params): logcat \"[sdk] 'product' {id=4} -> product/4\", Product #4 opens. Offers opens with the code applied.",
        listOf(
            OpenKeyValue("Host: product + {id: 4}", "product", mapOf("id" to "4")),
            OpenKeyValue("Host: offers + {code: DIWALI50}", "offers", mapOf("code" to "DIWALI50")),
        )
    ),
    GuideCase(
        "via AppStorys Campaign",
        "Redirect to = via AppStorys Campaign, pick (or paste the id of) a second campaign whose Trigger is \"via AppStorys Campaigns\".",
        "The tapped campaign closes and the second one appears. The host is not called and nothing is logged under DeepLinkTest. No campaign shown? The id isn't a live via-AppStorys campaign on this screen. Use the id box below to fire it without a tap.",
    ),
    GuideCase(
        "Close",
        "Redirect to = Close, on the CTA of any campaign type.",
        "The campaign hides, \"clicked\" is sent (not \"dismissed\"), the host is not called. Re-entering the screen can bring a banner back (known).",
    ),
)

private val triggers = listOf(
    GuideCase(
        "On Launch",
        "Trigger Type = On Launch. No event needed.",
        "The campaign shows as soon as its screen's campaigns load. Kill and relaunch the app, or press the button to re-enter Home.",
        listOf(OpenLink("Re-enter Home screen", "appstorys://demo/home"))
    ),
    GuideCase(
        "Event-Based: name only",
        "Trigger Type = Event-Based, pick the event (e.g. Login), no properties.",
        "Hidden until that exact event name is fired in this app session (case-sensitive). Fire it, and the campaign shows within a moment. Fired events last until the app process dies: force-stop to reset.\n" +
            "Home's own buttons send: Click Event -> Login {age: 21}, Logout Event -> Logout, AppStorys Success Event -> AppStorys Success. " +
            "\"Added to cart Event\" and \"Purchased Event\" on Home send NOTHING; the Added to cart / Purchased buttons below are guide-only names.",
        listOf(
            FireEvent("Fire Login", "Login"),
            FireEvent("Fire Logout", "Logout"),
            FireEvent("Fire AppStorys Success", "AppStorys Success"),
            FireEvent("Fire Added to cart", "Added to cart"),
            FireEvent("Fire Purchased", "Purchased"),
        )
    ),
    GuideCase(
        "Event-Based: with properties",
        "Same, then + Add event property: key, operator (eq, neq, gt, gte, lt, lte) and value, e.g. age gt 20.",
        "Shows only when a fired event carries every property and all conditions hold. Numbers compare numerically. A missing property fails the condition. Fire Login age 20 (fails \"gt 20\"), then age 21 (passes). Kotlin keeps every fired event, so one passing event is enough.",
        listOf(
            FireEvent("Fire Login {age: 20}", "Login", mapOf("age" to 20)),
            FireEvent("Fire Login {age: 21}", "Login", mapOf("age" to 21)),
            FireEvent("Fire Login {age: 30}", "Login", mapOf("age" to 30)),
        )
    ),
    GuideCase(
        "via AppStorys Campaigns (trigger)",
        "Trigger Type = via AppStorys Campaigns. The campaign stays hidden until another campaign's CTA points at its id (see the redirect above).",
        "Without a tap, nothing shows. Use the id box below to fire it by hand.",
    ),
    GuideCase(
        "PIP action-based",
        "PIP campaign with an action-based rule: the PIP is removed once the user performs the action (tap the small video).",
        "Tap the small PIP video: \"clicked\" is sent, and at the next refetch (leave and re-enter the screen, or relaunch) the PIP is gone. In-session it stays. Backend matches the event name only, so a \"clicked\" from ANY campaign also removes the PIP for that user.",
        listOf(OpenLink("Re-enter Home screen (refetch)", "appstorys://demo/home"))
    ),
)

@Composable
fun TestGuideScreen(padding: PaddingValues) {
    val context = LocalContext.current
    val app = context.applicationContext as App
    val toast = { text: String -> Toast.makeText(context, text, Toast.LENGTH_SHORT).show() }

    val run = { action: GuideAction ->
        when (action) {
            is OpenLink -> app.openLink(action.link, source = "guide")
            is OpenKeyValue -> app.openLink(action.key, source = "guide", params = action.params)
            is FireEvent -> {
                App.appStorys.trackEvents(event = action.event, metadata = action.props.ifEmpty { null })
                toast("Fired ${action.event} ${action.props}")
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text("Test Guide", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            Text(
                "Create the campaign on the dashboard as described, then fire or tap it here. " +
                    "Watch logcat, tag DeepLinkTest: [guide] = a button here, [sdk] = a real campaign tap.",
                fontSize = 13.sp,
                color = Color.DarkGray,
            )
        }
        item { SectionTitle("Redirects (CTA → Redirect to)") }
        items(redirects) { CaseCard(it, run) }
        item {
            ViaCampaignCard(onFire = { id ->
                App.appStorys.viaAppStorys("viaAppStorys$id")
                toast("Fired viaAppStorys$id")
            })
        }
        item { SectionTitle("Triggers (Configure Trigger)") }
        items(triggers) { CaseCard(it, run) }
        item {
            CustomEventCard(onFire = { name, props ->
                App.appStorys.trackEvents(event = name, metadata = props.ifEmpty { null })
                toast("Fired $name $props")
            })
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CardTitle("Back press")
                    Body("Event-Based trigger with a back-press property. This demo doesn't intercept the real Back key, so use the button: the first press shows the campaign, a later one runs the host's own back (toast).")
                    OutlinedButton(onClick = {
                        App.appStorys.handleBackPress { toast("No back-press campaign ready: host would go back now") }
                    }, modifier = Modifier.fillMaxWidth()) { Text("Simulate Back press") }
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) =
    Text(text, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0752ad), modifier = Modifier.padding(top = 8.dp))

@Composable
private fun CardTitle(text: String) = Text(text, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.Black)

@Composable
private fun Body(text: String, label: String? = null) {
    if (label != null) Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
    Text(text, fontSize = 13.sp, color = Color.DarkGray)
}

@Composable
private fun CaseCard(case: GuideCase, run: (GuideAction) -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            CardTitle(case.title)
            Body(case.dashboard, label = "DASHBOARD")
            Body(case.expect, label = "EXPECT")
            case.actions.forEach { action ->
                OutlinedButton(onClick = { run(action) }, modifier = Modifier.fillMaxWidth()) { Text(action.label) }
            }
        }
    }
}

@Composable
private fun ViaCampaignCard(onFire: (String) -> Unit) {
    var id by remember { mutableStateOf("") }
    Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            CardTitle("Fire a via-AppStorys campaign by id")
            Body("Same effect as a CTA tap, minus the tapped campaign closing. The target must be live on the current screen with trigger \"via AppStorys Campaigns\".")
            GuideField(id, "Campaign id") { id = it }
            OutlinedButton(onClick = { onFire(id.trim()) }, enabled = id.isNotBlank(), modifier = Modifier.fillMaxWidth()) {
                Text("Fire viaAppStorys<id>")
            }
        }
    }
}

@Composable
private fun CustomEventCard(onFire: (String, Map<String, Any>) -> Unit) {
    var name by remember { mutableStateOf("") }
    var key by remember { mutableStateOf("") }
    var value by remember { mutableStateOf("") }
    Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            CardTitle("Fire any event")
            Body("For the exact event name and property you set on the dashboard. Numbers are sent as numbers.")
            GuideField(name, "Event name") { name = it }
            GuideField(key, "Property key (optional)") { key = it }
            GuideField(value, "Property value") { value = it }
            OutlinedButton(onClick = {
                val typed: Any = value.trim().toLongOrNull() ?: value.trim().toDoubleOrNull() ?: value.trim()
                onFire(name.trim(), if (key.isBlank()) emptyMap() else mapOf(key.trim() to typed))
            }, enabled = name.isNotBlank(), modifier = Modifier.fillMaxWidth()) { Text("Fire event") }
        }
    }
}

@Composable
private fun GuideField(value: String, label: String, onChange: (String) -> Unit) =
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.Black,
            unfocusedTextColor = Color.Black,
            focusedLabelColor = Color.Black,
            unfocusedLabelColor = Color.Gray,
        ),
    )
