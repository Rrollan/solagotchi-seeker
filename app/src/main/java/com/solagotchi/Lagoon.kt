package com.solagotchi

import android.graphics.BitmapFactory
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.*
import kotlinx.coroutines.*
import kotlin.math.*

/** The shoreline, feet and gesture targets all share one measured baseline in screen space. */
@Composable
internal fun Lagoon(
    g:Garden, scene:SceneMotion, actions:TerraceActions, mood:Mood, motion:Boolean, active:Boolean,
    chart:PortfolioChart, index:Int, select:(Int)->Unit, dispatch:(TerraceItem)->Unit,
    w:Dp,h:Dp,top:Dp,safeBottom:Dp,start:Dp,end:Dp,profile:()->Unit
) {
    val d=LocalDensity.current
    val pet=g.p
    val night=pet.night
    val tight=h-top-safeBottom<707.dp || w<355.dp || d.fontScale>1.18f
    val safe=h-top-safeBottom
    val nav=if(tight) 60.dp else 72.dp
    val footPad=if(tight) 5.dp else 11.dp
    val rack=(safe*.146f).coerceIn(77.dp,135.dp)
    val rail=(safe*.026f).coerceIn(8.dp,28.dp)
    val floor=h-safeBottom-nav-footPad-rack-rail-(if(tight) 5.dp else 17.dp)
    var header by remember(w,h,d.fontScale){mutableStateOf(if(tight) 218.dp else 260.dp)}
    val roomDp=(floor-top-header+if(tight) 14.dp else 22.dp).coerceIn(104.dp,minOf(w*1.19f,524.dp))
    val room=with(d){roomDp.toPx()}
    val pxFloor=with(d){floor.toPx()}
    val sheetWidth=w.coerceAtMost(564.dp)
    val tone=if(night) Color(0xff1d1745) else Color(0xfffff7ec)
    val samples = chart.prices
    SceneFrame(g,scene,mood,active,motion,react=true,actions=actions,dispatch=dispatch)
    Box(Modifier.fillMaxSize().background(tone).interruptRoute(actions,scene)) {
        Shore(night,scene,pxFloor,Modifier.matchParentSize())
        Actor(pet,scene,room,motion,active,Modifier.matchParentSize(),horizon=floor/h)
        Box(Modifier.align(Alignment.TopCenter).offset(y=floor-roomDp).width(w*.94f).height(roomDp)
            .pipTouch(scene,false,pet.name,g.ru,launch=true,hat=pet.hat) { move ->
                actions.cancel()
                g.react(move,if(move==Move.SLEEP || move==Move.SPIN) "" else "pat",scene.contact)
            })
        Column(Modifier.align(Alignment.TopCenter).width(sheetWidth).padding(top=top,start=start+3.dp,end=end+3.dp)
            .heightIn(max=(floor-top-105.dp).coerceAtLeast(116.dp))
            .onSizeChanged{header=with(d){it.height.toDp()}}
            .verticalScroll(rememberScrollState())) {
            LagoonQuote(g, chart, index, motion, tight, select, profile, scene)
            if(pet.xp < 25 && !tight && g.panel.isEmpty()) {
                Row(Modifier.align(Alignment.CenterHorizontally).clip(RoundedCornerShape(18.dp))
                    .background(if(night)Color(0x80262154) else Color(0xbdffffff))
                    .terraceClick(motion,"Pip’s growth",click=profile)
                    .padding(horizontal=12.dp,vertical=6.dp),
                    verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(6.dp)){
                    Glyph("star",16)
                    Label("Hatchling  ·  "+(25-pet.xp)+" XP to grow",13,900,if(night)snow else Ink)
                    Symbol(TerraceIcon.NEXT,12,if(night)snow else Cobalt,-90f)
                }
            }
        }
        Column(Modifier.align(Alignment.BottomCenter).width(sheetWidth)
            .padding(start=start,end=end,bottom=safeBottom+footPad),horizontalAlignment=Alignment.CenterHorizontally){
            Row(Modifier.fillMaxWidth().height(rack),horizontalArrangement=Arrangement.SpaceEvenly){
                for(item in TerraceItem.entries) LagoonToy(g,item,scene,actions,motion, { dispatch(it) },
                    Modifier.weight(1f).fillMaxHeight(),tight)
            }
            Spacer(Modifier.height(rail))
            HomeNavigation(g,motion,tight,Modifier.fillMaxWidth().height(nav)){actions.cancel();select(samples.lastIndex)}
        }
        if(motion&&active) FlyingSlices(scene,actions,room,pet.hat,Modifier.matchParentSize(),pxFloor)
        GrowthMoment(g,scene,motion,active,Modifier.align(Alignment.TopCenter).offset(y=floor-roomDp).width(w).height(roomDp))
    }
}

// Keep the three controls independent of quote recomposition. The screen owner
// supplies their press streams even during the first restored-wallet frame.
internal class LagoonPressSources {
    val profile = MutableInteractionSource()
    val wallet = MutableInteractionSource()
    val more = MutableInteractionSource()
}

@Composable
private fun Modifier.headerAction(
    source: MutableInteractionSource, motion: Boolean, label: String, action: () -> Unit
): Modifier = terracePress(source, motion).clickable(
    interactionSource = source, indication = null, role = Role.Button, onClickLabel = label, onClick = action
)

@Composable
private fun LagoonHeader(
    g: Garden, mood: Mood, title: String, motion: Boolean, dense: Boolean,
    surface: Color, ink: Color, profile: () -> Unit
) {
    Box(Modifier.fillMaxWidth().heightIn(min = 52.dp), contentAlignment = Alignment.Center) {
        Box(Modifier.align(Alignment.CenterStart).size(48.dp).semantics {
            contentDescription = g.p.name + ", " + Growth.at(g.p.xp).title(g.ru) +
                if (g.hidden) "" else ", " + mood.terraceTitle(g.ru)
        }.headerAction(g.headerPress.profile, motion, g.l("Profile","Профиль"), profile),
            contentAlignment = Alignment.Center) { PipBadge(g.p, 42) }
        Row(Modifier.padding(horizontal = 50.dp).heightIn(min = 48.dp)
            .headerAction(g.headerPress.wallet, motion, g.l("Solana wallet","Кошелёк Solana")) { g.buzz(); g.panel = "wallet" }
            .clip(CircleShape).background(surface).padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            Glyph("wallet", 21)
            TerraceText(title, if (dense || title.length>16) 15 else 17, Modifier.weight(1f, false), 900, ink)
            Symbol(TerraceIcon.NEXT, 14, ink)
        }
        Box(Modifier.align(Alignment.CenterEnd).size(48.dp).semantics {
            contentDescription = g.l("Menu","Меню")
        }.headerAction(g.headerPress.more, motion, g.l("Menu","Меню")) { g.buzz(); g.panel = "quick" }, contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(41.dp).background(surface, CircleShape)) {
                for (i in -1..1) drawCircle(ink, size.width * .054f, center + Offset(size.width * .17f * i, 0f))
            }
        }
    }
}

/** One source, one price and one time range. All secondary actions live in the sheet. */
@Composable
private fun LagoonQuote(
    g: Garden, chart: PortfolioChart, at: Int, motion: Boolean, dense: Boolean,
    select: (Int) -> Unit, profile: () -> Unit, scene: SceneMotion
) {
    val points = chart.prices
    val report = g.report
    val focus = g.prefs.getString("focus", SOL)
    val q = terraceQuote(report, focus, g.hidden, g.ru)
    val token = report.coins.firstOrNull()
    val wallet = report.wallet != null
    val title = when {
        report.wallet == Basket -> if (dense) "Demo · Connect" else "Demo  ·  Connect wallet"
        g.owner!=null && report.wallet==g.owner -> g.prefs.getString("name."+g.owner,null) ?: q.source
        else -> q.source
    }
    val scrub = at in points.indices && at != points.lastIndex
    val price = if (scrub) {
        if (wallet) money(points[at]) else unitQuote(points[at])
    } else q.value
    val change = if (scrub || chart.observed) changeSince(points.first(), points[at]) else report.change
    val delta = when {
        scrub || chart.observed -> points[at] - points.first()
        report.change != null -> report.measured - report.previous
        else -> null
    }
    val period = when {
        chart.observed -> if (scrub) quoteTime(chart.times[at]) else g.l("from ","с ") + quoteTime(chart.times.first())
        scrub -> g.l("since start","от начала")
        report.partial -> g.l("24h · ","24 ч · ") + report.historical.size + "/" + report.coins.size
        else -> g.l("24h","24 ч")
    }
    val night = g.p.night
    val ink = if (night) Color.White else Color(0xff222044)
    val faint = if (night) Color(0xffcec7ec) else Color(0xff534968)
    val surface = if (night) Color(0x22ffffff) else Color(0xcdffffff)
    val gain = when {
        change == null || change == 0.0 -> faint
        change < 0 -> if (night) Color(0xffffa7bb) else Color(0xffb72249)
        else -> if (night) Color(0xff8cf4d0) else Color(0xff007254)
    }
    val status = when {
        g.hidden -> ""
        token==null && wallet && !report.demo && report.time>0 && (g.error || report.fromCache) -> "Saved balance  ·  Refresh"
        token == null && wallet && report.time > 0 && !report.demo && report.totalHeld == 0 -> g.l("Empty wallet", "Кошелёк пуст")
        token == null && report.totalHeld > 0 && !report.demo -> g.l("Missing prices", "Нет доступных цен")
        token == null -> if (g.busy) g.l("Fetching prices…","Загрузка…") else g.l("Prices unavailable · Tap to retry","Обновить")
        wallet && report.hasUnpricedAssets -> {
            val count = if (scrub) report.replayCoins.size else report.coins.size
            val stale = g.error || report.fromCache || g.now - report.time > 3600000L
            val label = if (stale) g.l("Cached · ","Кэш · ") else ""
            label + g.l("Priced ","Оценено ") + count + "/" + max(report.totalHeld, report.coins.size)
        }
        g.error || report.fromCache || g.now - report.time > 3600000L -> g.l("Cached ","Кэш ") + quoteTime(report.time)
        wallet && points.isEmpty() -> g.l("Collecting history","Собираем историю")
        else -> ""
    }
    LagoonHeader(g, report.mood, title, motion, dense, surface, ink, profile)

    val scale = LocalDensity.current.fontScale
    val size = when {
        price.length > 14 -> 24
        price.length > 10 -> if (dense) 26 else 33
        price.length > 7 -> if (dense) 32 else 41
        dense -> 41
        else -> 46
    }
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.heightIn(min = 48.dp).terraceClick(motion) {
            g.buzz()
            when {
                g.hidden -> g.setHomePrivacy(false)
                scrub -> select(points.lastIndex)
                token == null -> if (!g.busy) g.refresh(true)
                else -> g.openDetail()
            }
        }, contentAlignment = Alignment.Center) {
            TerraceText(price, (size / max(1f, scale / 1.12f)).roundToInt(), weight = 900, color = ink)
        }
        if (g.hidden) {
            IconControl(TerraceIcon.CLOSED, g.l("Show amounts","Показать суммы"), motion) {
                g.setHomePrivacy(false)
            }
        } else if (wallet && !report.demo && token==null && report.time>0L && report.totalHeld==0 && !g.error && !report.fromCache) {
            Row(Modifier.heightIn(min=63.dp),horizontalArrangement=Arrangement.spacedBy(10.dp),
                verticalAlignment=Alignment.CenterVertically){
                for(receive in listOf(true,false)){
                    Box(Modifier.clip(CircleShape).background(if(receive)DuoPurple else surface)
                        .terraceClick(motion){
                            g.paymentAsset=Currency.SOL
                            g.panel=if(receive)"pay-receive" else "wallet-buy"
                            g.buzz()
                        }.heightIn(min=48.dp).padding(horizontal=19.dp),contentAlignment=Alignment.Center) {
                        TerraceText(if(receive)"Receive" else "Buy SOL",16,weight=900,color=if(receive)snow else ink)
                    }
                }
            }
            TerraceText("Empty wallet  ·  Refresh",14,Modifier.terraceClick(motion){if(!g.busy)g.refreshWallet()}.padding(12.dp),color=faint)
        } else {
            Row(Modifier.heightIn(min = 23.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                if (change != null) {
                    val absolute = delta?.let { signedUsd(it) }
                    if (absolute != null && absolute.length < 11 && scale < 1.35f)
                        TerraceText(absolute, if (dense) 14 else 16, weight = 850, color = gain)
                    TerraceText("(" + pct(change).replace('-', '−') + ")", if (dense) 14 else 16, weight = 900, color = gain)
                    TerraceText(period, if (dense) 12 else 13, color = faint)
                }
            }
            if (points.isNotEmpty()) {
                PortfolioTrace(points, at, scene, night, motion, g.ru, "$title · $price · $period",
                    Modifier.fillMaxWidth().height(if(scrub || status.isNotEmpty()) 50.dp else if(dense) 58.dp else 70.dp), select)
            } else Spacer(Modifier.height(32.dp))
            if(scrub || status.isNotEmpty()) {
                val driver=if(chart.observed || !scrub) null else report.impactAt(at)
                val label=if(!scrub)status else driver?.let { "${at+1}/24  ·  ${it.first} ${signedUsd(it.second)}" }
                    ?: if(chart.observed) "From "+quoteTime(chart.times.first()) else sampleLabel(at,g.ru)
                Row(Modifier.heightIn(min=40.dp).terraceClick(motion) {
                    if(scrub) select(points.lastIndex)
                    else if(token==null || report.fromCache || g.error) g.refresh(true) else g.openDetail()
                },verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)){
                    TerraceText(label,13,color=faint)
                    if(scrub) TerraceText("Now",13,weight=900,color=if(night)Color(0xff98ffdc) else DuoPurple)
                }
            }
            if(token!=null) SourceLinks(report,true,Modifier.fillMaxWidth(),motion,g.ru,centered=true)
        }
    }
}

@Composable
internal fun ShoreMenu(g: Garden) {
    val motion=systemMotionEnabled()
    @Composable fun Tool(name:String,icon:TerraceIcon,action:()->Unit) {
        Row(Modifier.fillMaxWidth().heightIn(min=55.dp).terraceClick(motion) {
            g.buzz(); action()
        },verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(15.dp)) {
            Symbol(icon,22,Cobalt)
            Label(name,17,850,Ink,Modifier.weight(1f))
            Symbol(TerraceIcon.NEXT,16,Soft,-90f)
        }
    }
    Column(Modifier.fillMaxWidth().padding(bottom=18.dp)) {
        if(!g.hidden && g.report.timeline().canReplay()) {
            Row(Modifier.fillMaxWidth().background(Color(0xffeeedff),RoundedCornerShape(22.dp))
                .heightIn(min=67.dp).terraceClick(motion) {g.buzz();g.panel="rewind"}
                .padding(horizontal=14.dp),verticalAlignment=Alignment.CenterVertically,
                horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                Symbol(TerraceIcon.PLAY,36,Cobalt)
                Label("Replay day",18,900,Ink,Modifier.weight(1f))
                Symbol(TerraceIcon.NEXT,17,Cobalt,-90f)
            }
            Spacer(Modifier.height(9.dp))
        }
        Column(Modifier.padding(horizontal=10.dp)) {
            Tool(if(g.hidden)"Show amounts" else "Hide amounts",if(g.hidden) TerraceIcon.EYE else TerraceIcon.CLOSED) {
                g.panel="";g.setHomePrivacy(!g.hidden)
            }
            Tool("Scan QR",TerraceIcon.SCAN) {g.panel="";g.page=2}
            Tool("Widgets",TerraceIcon.HOME) {g.panel="widgets"}
            Tool("Settings",TerraceIcon.GEAR) {g.panel="settings"}
        }
    }
}

@Composable
private fun LagoonToy(g:Garden,item:TerraceItem,scene:SceneMotion,actions:TerraceActions,motion:Boolean,
                      dispatch:(TerraceItem)->Unit,modifier:Modifier,dense:Boolean){
    val press=remember{MutableInteractionSource()}
    val icon=when(item){
        TerraceItem.FEED->R.drawable.terrace_feed
        TerraceItem.PLAY->R.drawable.terrace_play
        TerraceItem.DROPS->R.drawable.terrace_drops
    }
    val still=androidx.compose.ui.res.painterResource(icon)
    Column(modifier.testTag("terrace-${item.name}").terracePress(press,motion,.84f)
        .clickable(press,null,role=Role.Button) {
            if(item!=TerraceItem.FEED)g.buzz()
            actions.activate(item,scene.time,motion,dispatch)
        },horizontalAlignment=Alignment.CenterHorizontally){
        Box(Modifier.weight(1f).fillMaxWidth().onGloballyPositioned{
            if(item==TerraceItem.FEED)actions.origin=it.boundsInRoot().center
        },contentAlignment=Alignment.Center){
            val effect=Modifier.fillMaxHeight().aspectRatio(1f,false).graphicsLayer{
                val t=if(motion)scene.time else 0f
                val pop=if(motion)actions.openness(item,t)else 0f
                val beat=sin(t*2.14f+item.ordinal*1.9f)
                rotationZ=(if(motion)beat*2.8f else 0f)+pop*8f
                translationY=if(motion)-size.height*(.025f*beat+.116f*pop)else 0f
                scaleX=1.1f+pop*.1f; scaleY=scaleX
            }
            if(motion)CoveIcon(item,null,scene,actions,true,effect)else Image(still,null,effect)
        }
        TerraceText(item.title(g.ru),if(dense)15 else 18,weight=900,center=true)
    }
}

@Composable
internal fun ShoreInset(night: Boolean, scene: SceneMotion, modifier: Modifier) {
    BoxWithConstraints(modifier) {
        val floor = with(LocalDensity.current) { maxHeight.toPx() * .84f }
        Shore(night, scene, floor, Modifier.matchParentSize())
    }
}

@Composable
private fun Shore(night:Boolean,scene:SceneMotion,floor:Float,modifier:Modifier) {
    val resources=LocalResources.current
    val day by produceState<ImageBitmap?>(null,resources,night){
        value=withContext(Dispatchers.IO){
            BitmapFactory.decodeResource(resources,if(night)R.drawable.cove_night else R.drawable.cove_day).asImageBitmap()
        }
    }
    val sky=if(night)Color(0xff211949)else Color(0xfffff7eb)
    val sand=if(night)Color(0xff190f38)else Color(0xffffedcf)
    val art=day
    Canvas(modifier.graphicsLayer().drawWithCache {
        val w=size.width
        val h=size.height
        val ratio=if(art!=null)art.width.toFloat()/art.height else .8f
        val backdropW=max(w*1.05f,min(floor*.72f,w*1.19f))
        val backdropH=backdropW/ratio
        val base=if(night).735f else .844f
        val origin=floor-base*backdropH
        val end=origin+backdropH
        val fadeTop=Brush.verticalGradient(0f to sky,.5f to sky.copy(.985f),.72f to sky.copy(.82f),1f to sky.copy(0f),
            startY=origin,endY=origin+backdropH*(if(night).217f else .319f))
        val fadeBottom=Brush.verticalGradient(listOf(sand.copy(0f),sand),floor+backdropH*.028f,end)
        val ground=Brush.verticalGradient(listOf(sand,sky),end,h.coerceAtLeast(end+1f))
        val bounds=IntSize(backdropW.roundToInt(),backdropH.roundToInt())
        // The sky continues through the system bar. Keep the central column free of texture.
        val skyEnd = origin + backdropH * (if (night) .20f else .323f)
        val blueHour = if (night) Color(0xff161336) else Color(0xffc8e9ff)
        val horizon = if (night) Color(0xff302460) else Color(0xffffebdf)
        val highSky = Brush.verticalGradient(0f to blueHour,
            .50f to (if (night) Color(0xff241c53) else Color(0xfff0ecff)),
            .77f to horizon, 1f to horizon.copy(0f), endY = skyEnd.coerceAtLeast(1f))
        val cloud = Path().apply {
            moveTo(-.15f, .015f)
            cubicTo(-.13f,-.045f,-.066f,-.065f,-.033f,-.045f)
            cubicTo(-.02f,-.114f,.083f,-.107f,.086f,-.034f)
            cubicTo(.118f,-.057f,.161f,-.035f,.16f,-.007f)
            cubicTo(.204f,-.008f,.224f,.008f,.23f,.026f)
            cubicTo(.146f,.037f,.009f,.037f,-.15f,.015f)
            close()
        }
        onDrawBehind {
            drawRect(sky)
            val drift=scene.backdropOffset*.012f+scene.look*.009f
            if(art!=null)drawImage(art,dstOffset=IntOffset(((w-backdropW)*.5f+w*drift).roundToInt(),
                origin.roundToInt()),dstSize=bounds,filterQuality=FilterQuality.Medium)
            drawRect(fadeTop)
            if (skyEnd > w * .4f) {
                drawRect(highSky)
                if (night) {
                    repeat(14) { i ->
                        val x = (.033f + (i*37%17)*.026f)
                        if (x < .235f) {
                            val y = skyEnd*(.20f + (i*71%19)*.039f)
                            drawCircle(Color.White.copy(.40f), w*(.0015f + (i%3)*.0013f),
                                Offset(w*((if(i%2==0)x else 1f-x) + drift),y))
                        }
                    }
                } else {
                    val glide = .020f * sin(scene.time * .22f) + drift
                    translate(w*(-.046f + glide),skyEnd*.615f) {
                        scale(w, w, Offset.Zero) { drawPath(cloud, Color.White, .68f) }
                    }
                    translate(w*(1.015f + glide*.6f),skyEnd*.455f) {
                        scale(-.72f*w,.72f*w,Offset.Zero) { drawPath(cloud,Color.White,.62f) }
                    }
                }
            }
            drawRect(fadeBottom,Offset(0f,floor),Size(w,h-floor))
            if(end<h)drawRect(ground,Offset(0f,end-1f),Size(w,h-end+1f))
        }
    }){}
    Canvas(modifier.graphicsLayer()){
        val w=size.width
        val backdropH=max(w*1.05f,min(floor*.72f,w*1.19f))/.8f
        val origin=floor-(if(night).735f else .844f)*backdropH
        val drift=scene.backdropOffset*.012f+scene.look*.009f
        val t=scene.time
        for(i in 0..16) {
            val pulse=max(0f,sin(i*5.872f+t*(1.53f+i%4*.14f)))
            val r=(.0021f+.0041f*pulse)*w
            val x=w*((i*137%103)/103f+.018f*sin(.63f*t+3*i)+drift)
            val y=origin+backdropH*((if(night).583f else .585f)+.110f*(i*197%101)/101)
            drawLine(Color.White,Offset(x-r*2,y),Offset(x+r*2,y),r*.64f,StrokeCap.Round,alpha=pulse*.79f)
            if(i%3==0)drawLine(Color.White,Offset(x,y-r*2),Offset(x,y+r*2),r*.50f,StrokeCap.Round,alpha=pulse*.8f)
        }
    }
}
