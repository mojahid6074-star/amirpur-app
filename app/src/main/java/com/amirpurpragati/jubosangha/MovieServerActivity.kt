package com.amirpurpragati.jubosangha

import android.annotation.SuppressLint
import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView

class MovieServerActivity : Activity() {

    private lateinit var webView: WebView
    private lateinit var progressBar: ProgressBar
    private lateinit var statusText: TextView

    private val mainHandler = Handler(Looper.getMainLooper())
    private val revealRunnable = Runnable {
        if (::webView.isInitialized && webView.visibility != View.VISIBLE) {
            webView.visibility = View.VISIBLE
        }
    }

    private val websiteUrl = "https://ashpdw.movielinkbd.de/"

    // পরিচিত বিজ্ঞাপন নেটওয়ার্কের ডোমেইন। প্রয়োজনীয় ভিডিও/পোস্টারের ডোমেইন এখানে যোগ করবেন না।
    private val blockedDomains = listOf(
        "doubleclick.net",
        "googlesyndication.com",
        "googleadservices.com",
        "adservice.google.com",
        "adnxs.com",
        "popads.net",
        "popcash.net",
        "propellerads.com",
        "exoclick.com",
        "exosrv.com",
        "adsterra.com",
        "trafficjunky.net",
        "taboola.com",
        "outbrain.com",
        "mgid.com",
        "hilltopads.net",
        "onclickads.net",
        "adskeeper.com",
        "zedo.com",
        "criteo.com"
    )

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.rgb(8, 18, 31)
        window.navigationBarColor = Color.rgb(8, 18, 31)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(8, 18, 31))
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        root.addView(createHeader())

        val loadingRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12), dp(3), dp(12), dp(3))
            setBackgroundColor(Color.rgb(13, 29, 45))
        }

        progressBar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            isIndeterminate = true
            visibility = View.GONE
        }
        loadingRow.addView(
            progressBar,
            LinearLayout.LayoutParams(0, dp(3), 1f)
        )

        statusText = TextView(this).apply {
            text = "মুভি লোড হচ্ছে..."
            textSize = 10f
            setTextColor(Color.rgb(180, 196, 211))
            setPadding(dp(8), 0, 0, 0)
        }
        loadingRow.addView(statusText)
        root.addView(
            loadingRow,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(22)
            )
        )

        webView = WebView(this)
        webView.setBackgroundColor(Color.rgb(8, 18, 31))
        webView.visibility = View.INVISIBLE
        webView.layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            0,
            1f
        )

        val settings = webView.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.loadsImagesAutomatically = true
        settings.mediaPlaybackRequiresUserGesture = true
        settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
        settings.javaScriptCanOpenWindowsAutomatically = false
        settings.setSupportMultipleWindows(false)
        settings.cacheMode = WebSettings.LOAD_DEFAULT
        settings.userAgentString = settings.userAgentString

        webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                progressBar.visibility = if (newProgress in 1..99) View.VISIBLE else View.GONE
                statusText.text = if (newProgress < 100) {
                    "মুভি লোড হচ্ছে... $newProgress%"
                } else {
                    "মুভি সার্ভার প্রস্তুত"
                }

                if (newProgress >= 35) {
                    injectPageCleanup(revealAfterRun = false)
                }
            }

            // নতুন পপ-আপ উইন্ডো বন্ধ রাখা হয়।
            override fun onCreateWindow(
                view: WebView?,
                isDialog: Boolean,
                isUserGesture: Boolean,
                resultMsg: android.os.Message?
            ): Boolean = false
        }

        webView.webViewClient = object : WebViewClient() {

            override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                super.onPageStarted(view, url, favicon)
                mainHandler.removeCallbacks(revealRunnable)
                webView.visibility = View.INVISIBLE
                mainHandler.postDelayed(revealRunnable, 3500)
            }

            override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?
            ): Boolean {
                val url = request?.url?.toString() ?: return false
                return isBlocked(url)
            }

            @Suppress("DEPRECATION")
            override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
                return url?.let { isBlocked(it) } ?: false
            }

            override fun shouldInterceptRequest(
                view: WebView?,
                request: WebResourceRequest?
            ): WebResourceResponse? {
                val url = request?.url?.toString() ?: return super.shouldInterceptRequest(view, request)
                return if (isBlocked(url)) {
                    WebResourceResponse(
                        "text/plain",
                        "UTF-8",
                        204,
                        "No Content",
                        emptyMap(),
                        java.io.ByteArrayInputStream(ByteArray(0))
                    )
                } else {
                    super.shouldInterceptRequest(view, request)
                }
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                injectPageCleanup(revealAfterRun = true)
            }
        }

        root.addView(webView)
        root.addView(createFooter())
        setContentView(root)

        if (savedInstanceState != null) {
            webView.restoreState(savedInstanceState)
        } else {
            webView.loadUrl(websiteUrl)
        }
    }

    private fun createHeader(): View {
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), dp(8), dp(12), dp(8))
            setBackgroundColor(Color.rgb(8, 18, 31))
        }

        val logo = ImageView(this).apply {
            scaleType = ImageView.ScaleType.FIT_CENTER
            val logoId = resources.getIdentifier("club_logo", "drawable", packageName)
            if (logoId != 0) {
                setImageResource(logoId)
            } else {
                setImageDrawable(makeFallbackLogo())
            }
        }
        header.addView(
            logo,
            LinearLayout.LayoutParams(dp(48), dp(48))
        )

        val titleColumn = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), 0, 0, 0)
        }

        val clubName = TextView(this).apply {
            text = "আমিরপুর প্রগতি যুব সংঘ"
            textSize = 15f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
        }
        val pageName = TextView(this).apply {
            text = "MOVIE SERVER"
            textSize = 13f
            setTextColor(Color.rgb(255, 199, 45))
            typeface = Typeface.DEFAULT_BOLD
        }
        titleColumn.addView(clubName)
        titleColumn.addView(pageName)

        header.addView(
            titleColumn,
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        )

        val refresh = TextView(this).apply {
            text = "⟳"
            textSize = 30f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(255, 199, 45))
            contentDescription = "Refresh"
            setOnClickListener {
                if (::webView.isInitialized) webView.reload()
            }
        }
        header.addView(refresh, LinearLayout.LayoutParams(dp(42), dp(48)))

        return header
    }

    private fun createFooter(): View {
        val footer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(10), dp(12), dp(10))
            setBackground(
                GradientDrawable(
                    GradientDrawable.Orientation.TOP_BOTTOM,
                    intArrayOf(Color.rgb(12, 83, 57), Color.rgb(7, 49, 39))
                ).apply { cornerRadius = dp(0).toFloat() }
            )
        }

        val club = TextView(this).apply {
            text = "আমিরপুর প্রগতি যুব সংঘ"
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }
        val slogan = TextView(this).apply {
            text = "আমাদের ক্লাব, আমাদের গর্ব"
            textSize = 12f
            setTextColor(Color.rgb(255, 218, 120))
            gravity = Gravity.CENTER
        }
        val community = TextView(this).apply {
            text = "খেলাধুলা, ঐক্য ও সমাজসেবায় আমরা একসাথে।"
            textSize = 10f
            setTextColor(Color.rgb(225, 239, 231))
            gravity = Gravity.CENTER
        }
        val copyright = TextView(this).apply {
            text = "© ২০২৬ আমিরপুর প্রগতি যুব সংঘ। সর্বস্বত্ব সংরক্ষিত।"
            textSize = 9f
            setTextColor(Color.rgb(205, 222, 211))
            gravity = Gravity.CENTER
        }
        val credit = TextView(this).apply {
            text = "Developed with ❤️ for Amirpur Pragati Jubo Sangha"
            textSize = 9f
            setTextColor(Color.rgb(255, 218, 120))
            gravity = Gravity.CENTER
        }

        footer.addView(club)
        footer.addView(slogan)
        footer.addView(community)
        footer.addView(copyright)
        footer.addView(credit)
        return footer
    }

    private fun makeFallbackLogo(): android.graphics.drawable.Drawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(Color.rgb(16, 105, 75))
            setStroke(dp(2), Color.rgb(255, 199, 45))
        }
    }

    private fun isBlocked(rawUrl: String): Boolean {
        return try {
            val host = Uri.parse(rawUrl).host?.lowercase() ?: return false
            blockedDomains.any { domain ->
                host == domain || host.endsWith(".$domain")
            }
        } catch (_: Exception) {
            false
        }
    }

    /**
    - ১. পিন করা ও মুভি কার্ডগুলো মোবাইলে পাশাপাশি ২টা করে স
    ২. ১৮+ ও romance জাতীয় কনটেন্ট লুকায়৩. মুভি/সিরিজের ভেতরের পেজে ওয়েবসাইটের বাড়তি ঠিকানা/জঞ্জাল লুকিয   শুধু ভিডিও/প্লেয়ার এবং ওয়েব সিরিজের এপিসোড অংশ প্রাধান্য দেয     */
    private fun injectPageCleanup(revealAfterRun: Boolean = true) {
        val script = """
            (function () {
              const normalize = (value) => (value || '')
                .replace(/\s+/g, ' ')
                .trim()
                .toLowerCase();

              const hasBlockedGenre = (text) => {
                const t = normalize(text);
                if (!t) return false;
                return (
                  t.includes('18+') ||
                  t.includes('১৮+') ||
                  /\badult\b/.test(t) ||
                  t.includes('অ্যাডাল্ট') ||
                  /\bromance\b/.test(t) ||
                  /\bromantic\b/.test(t) ||
                  t.includes('রোমান্স') ||
                  t.includes('রোমান্টিক')
                );
              };

              const hasEpisodeInfo = (text) => {
                const t = normalize(text);
                if (!t) return false;
                return (
                  /\bepisode\b/.test(t) ||
                  /\bepisodes\b/.test(t) ||
                  /\bep[\s._-]*\d+\b/.test(t) ||
                  /\bs\d{1,2}[\s._-]*e\d{1,2}\b/.test(t) ||
                  t.includes('এপিসোড') ||
                  t.includes('পর্ব')
                );
              };

              const isDetailOrWatchPage = () => {
                const path = normalize(location.pathname);
                const hasPlayer = document.querySelector('video, iframe[src*="player"], iframe[src*="embed"], iframe[src*="stream"], iframe[src*="video"]');
                const hasEpisodeEls = Array.from(document.querySelectorAll('a, button, select, option, div, li, span'))
                  .some(el => {
                    const txt = normalize(el.innerText || el.textContent);
                    return txt.length > 0 && txt.length < 40 && hasEpisodeInfo(txt);
                  });
                const isHome = path === '/' || path === '' || path === '/index.html';
                return Boolean(hasPlayer || (!isHome && (hasEpisodeEls || document.querySelectorAll('article, .card, .movie-card').length < 4)));
              };

              function injectMobileGridAndPlayerStyles() {
                let styleTag = document.getElementById('amirpur-mobile-layout-style');
                if (!styleTag) {
                  styleTag = document.createElement('style');
                  styleTag.id = 'amirpur-mobile-layout-style';
                  document.head.appendChild(styleTag);
                }

                styleTag.textContent = `
                  html, body {
                    max-width: 100% !important;
                    overflow-x: hidden !important;
                    background-color: #08121f !important;
                  }

                  /* Pinned & movie card containers in a clean 2-column mobile grid */
                  [class*="pinned"], [id*="pinned"],
                  .movies-grid, .movie-grid, .posts-grid, .post-grid,
                  .cards-grid, .grid, .row {
                    display: grid !important;
                    grid-template-columns: repeat(2, minmax(0, 1fr)) !important;
                    gap: 10px !important;
                    width: 100% !important;
                    max-width: 100% !important;
                    box-sizing: border-box !important;
                  }

                  /* Individual cards inside grids or pinned rows */
                  [class*="pinned"] > *,
                  .movies-grid > *, .movie-grid > *,
                  .posts-grid > *, .post-grid > *,
                  .cards-grid > *, .grid > * {
                    width: 100% !important;
                    max-width: 100% !important;
                    min-width: 0 !important;
                    margin: 0 !important;
                    box-sizing: border-box !important;
                  }

                  img, video, iframe {
                    max-width: 100% !important;
                    height: auto !important;
                  }

                  video, iframe {
                    min-height: 210px !important;
                    background: #000 !important;
                  }
                `;
              }

              function arrangePinnedCardsTwoPerRow(rootScope) {
                if (!rootScope) return;

                // Find pinned cards/containers and pair consecutive pinned items in 2-column rows
                const pinnedBadges = Array.from(rootScope.querySelectorAll('span, div, a, button, p'))
                  .filter(el => {
                    const txt = normalize(el.innerText || el.textContent);
                    return txt === 'pinned' || txt === 'pin';
                  });

                const pinnedCards = [];
                pinnedBadges.forEach(badge => {
                  const card = badge.closest('article, .card, .movie, .post, .item, a, div');
                  if (card && card !== document.body && !pinnedCards.includes(card) && !card.contains(badge.parentElement?.parentElement?.parentElement)) {
                    // Pick the card element that has an image or movie title
                    let candidate = badge.parentElement;
                    for (let i = 0; i < 4 && candidate && candidate !== rootScope && candidate !== document.body; i++) {
                      if (candidate.querySelector('img') && candidate.getBoundingClientRect().height > 120) {
                        break;
                      }
                      candidate = candidate.parentElement;
                    }
                    const finalCard = candidate || card;
                    if (finalCard && !pinnedCards.includes(finalCard)) {
                      pinnedCards.push(finalCard);
                    }
                  }
                });

                // Group sibling pinned cards into 2-column grid rows
                const parentGroups = new Map();
                pinnedCards.forEach(card => {
                  const parent = card.parentElement;
                  if (!parent || parent === document.body) return;
                  if (!parentGroups.has(parent)) parentGroups.set(parent, []);
                  parentGroups.get(parent).push(card);
                });

                parentGroups.forEach((cards, parent) => {
                  if (cards.length >= 2) {
                    parent.style.setProperty('display', 'grid', 'important');
                    parent.style.setProperty('grid-template-columns', 'repeat(2, minmax(0, 1fr))', 'important');
                    parent.style.setProperty('gap', '10px', 'important');
                    parent.style.setProperty('width', '100%', 'important');
                    parent.style.setProperty('box-sizing', 'border-box', 'important');
                    cards.forEach(c => {
                      c.style.setProperty('width', '100%', 'important');
                      c.style.setProperty('max-width', '100%', 'important');
                      c.style.setProperty('min-width', '0', 'important');
                      c.style.setProperty('margin', '0', 'important');
                    });
                  }
                });
              }

              const show = (element) => {
                if (!element) return;
                element.style.setProperty('display', '', 'important');
                element.style.setProperty('visibility', 'visible', 'important');
                element.style.setProperty('opacity', '1', 'important');
                element.removeAttribute('data-amirpur-hidden');
              };

              const hide = (element) => {
                if (!element || element === document.body || element === document.documentElement) return;
                if (element.hasAttribute('data-amirpur-keep')) return;
                element.style.setProperty('display', 'none', 'important');
                element.setAttribute('data-amirpur-hidden', 'true');
              };

              function ensureSearchAtTop() {
                if (isDetailOrWatchPage()) return null;

                let wrapper = document.querySelector('[data-amirpur-search-wrapper="true"]');
                const forms = Array.from(document.querySelectorAll('form'));
                const searchForm = forms.find(form => {
                  const action = normalize(form.getAttribute('action'));
                  const hasSearchInput = Array.from(form.querySelectorAll('input')).some(input => {
                    const type = normalize(input.getAttribute('type'));
                    const name = normalize(input.getAttribute('name'));
                    const placeholder = normalize(input.getAttribute('placeholder'));
                    const id = normalize(input.getAttribute('id'));
                    const cls = normalize(input.getAttribute('class'));
                    return type === 'search' || name === 's' || name.includes('search') ||
                      id.includes('search') || cls.includes('search') ||
                      placeholder.includes('search') || placeholder.includes('সার্চ') ||
                      placeholder.includes('খুঁজুন');
                  });
                  return hasSearchInput || action.includes('search');
                });

                if (searchForm) {
                  if (!wrapper) {
                    wrapper = document.createElement('div');
                    wrapper.setAttribute('data-amirpur-search-wrapper', 'true');
                  }
                  wrapper.setAttribute('data-amirpur-keep', 'true');
                  wrapper.style.cssText =
                    'display:block!important;visibility:visible!important;width:100%!important;' +
                    'box-sizing:border-box!important;padding:10px 12px!important;background:#102238!important;';

                  if (searchForm.parentElement !== wrapper) {
                    wrapper.appendChild(searchForm);
                  }
                  if (document.body && document.body.firstChild !== wrapper) {
                    document.body.insertBefore(wrapper, document.body.firstChild);
                  }
                  show(wrapper);
                  show(searchForm);
                  Array.from(searchForm.querySelectorAll('*')).forEach(el => {
                    el.removeAttribute('data-amirpur-hidden');
                    if (getComputedStyle(el).display === 'none') {
                      el.style.setProperty('display', '', 'important');
                    }
                  });
                  return wrapper;
                }
                return null;
              }

              function findMainContentContainer(searchWrapper) {
                const preferredSelectors = [
                  'main',
                  '#content',
                  '#primary',
                  '.site-content',
                  '.main-content',
                  '.content-area',
                  '[role="main"]'
                ];

                for (const sel of preferredSelectors) {
                  const candidate = document.querySelector(sel);
                  if (candidate && candidate !== document.body && candidate !== searchWrapper) {
                    const rect = candidate.getBoundingClientRect();
                    const mediaOrLinks = candidate.querySelectorAll('img, video, iframe, a').length;
                    if (mediaOrLinks > 0 || rect.height > 180) {
                      return candidate;
                    }
                  }
                }

                const bodyChildren = Array.from(document.body ? document.body.children : [])
                  .filter(el => el !== searchWrapper && el.tagName !== 'SCRIPT' && el.tagName !== 'STYLE');

                let bestEl = null;
                let bestScore = -1;

                bodyChildren.forEach(el => {
                  const tag = el.tagName;
                  if (['HEADER', 'FOOTER', 'NAV', 'ASIDE'].includes(tag)) return;
                  const rect = el.getBoundingClientRect();
                  const cardsOrMedia = el.querySelectorAll('article, .movie, .post, .card, img, video, iframe').length;
                  const textLen = normalize(el.innerText).length;
                  const score = cardsOrMedia * 25 + Math.min(textLen, 4000) * 0.05 + (rect.height > 150 ? 50 : 0);
                  if (score > bestScore && (cardsOrMedia > 0 || textLen > 60)) {
                    bestScore = score;
                    bestEl = el;
                  }
                });

                return bestEl || (bodyChildren.length > 0 ? bodyChildren[0] : null);
              }

              function markAncestorsKeep(element) {
                let current = element;
                while (current && current !== document.documentElement) {
                  current.setAttribute('data-amirpur-keep', 'true');
                  current.removeAttribute('data-amirpur-hidden');
                  if (getComputedStyle(current).display === 'none') {
                    current.style.setProperty('display', '', 'important');
                  }
                  current = current.parentElement;
                }
              }

              function cleanWatchOrSeriesDetail(mainContent) {
                if (!mainContent || !isDetailOrWatchPage()) return;

                // Mark video players, watch/play/download buttons, and episode lists/controls to keep
                const keepSelectors = mainContent.querySelectorAll(
                  'video, iframe, [class*="player"], [id*="player"], [class*="episode"], [id*="episode"], ' +
                  '[class*="season"], [id*="season"], a, button, select'
                );

                keepSelectors.forEach(el => {
                  const txt = normalize(el.innerText || el.textContent);
                  const isMedia = el.tagName === 'VIDEO' || el.tagName === 'IFRAME';
                  const isEpisode = hasEpisodeInfo(txt) || normalize(el.className).includes('episode') || normalize(el.id).includes('episode');
                  const isAction = /\b(play|watch|stream|download|server|mirror)\b/.test(txt) || txt.includes('দেখুন') || txt.includes('প্লে');
                  if (isMedia || isEpisode || (isAction && txt.length < 60)) {
                    markAncestorsKeep(el);
                    el.setAttribute('data-amirpur-keep', 'true');
                    show(el);
                  }
                });

                // Hide website address/domain labels, breadcrumbs, share/comment/meta noise
                mainContent.querySelectorAll(
                  '.breadcrumb, .breadcrumbs, nav[aria-label*="breadcrumb"], ' +
                  '.share, .social-share, .comments, #comments, .comment-respond, ' +
                  '.post-meta, .entry-meta, .tags, .tag-links, .site-info'
                ).forEach(el => {
                  if (!el.hasAttribute('data-amirpur-keep')) hide(el);
                });

                mainContent.querySelectorAll('p, div, span, a').forEach(el => {
                  if (el.hasAttribute('data-amirpur-keep')) return;
                  if (el.querySelector('video, iframe, button, a[href*="episode"], a[href*="ep"]')) return;
                  const txt = normalize(el.innerText || el.textContent);
                  if (!txt || txt.length > 180) return;
                  if (txt.includes('movielinkbd') || txt.includes('movie-link-bd') || /^https?:\/\//.test(txt)) {
                    hide(el);
                  }
                });
              }

              function hideAdultAndRomanceItems(rootScope) {
                if (!rootScope) return;

                const items = Array.from(rootScope.querySelectorAll(
                  'article, section, .card, .movie, .post, .item, a, button, li, h1, h2, h3, h4, span'
                ));

                items.forEach(el => {
                  if (el === document.body || el === document.documentElement) return;
                  if (el.closest('[data-amirpur-search-wrapper="true"]')) return;
                  const text = normalize(el.innerText || el.textContent);
                  const href = normalize(el.getAttribute && el.getAttribute('href'));
                  const cls = normalize(el.getAttribute && el.getAttribute('class'));

                  if (hasBlockedGenre(text) || hasBlockedGenre(href) || hasBlockedGenre(cls)) {
                    let card = el.closest('article, .card, .movie, .post, .item, li');
                    if (!card && el.tagName.match(/^H[1-4]$|^SPAN$|^A$|^BUTTON$/)) {
                      let parent = el.parentElement;
                      for (let i = 0; i < 5 && parent && parent !== rootScope && parent !== document.body; i++) {
                        const pText = normalize(parent.innerText);
                        const hasMedia = parent.querySelectorAll('img, a').length > 0;
                        if (hasMedia && pText.length > 0 && pText.length < 700) {
                          card = parent;
                          break;
                        }
                        parent = parent.parentElement;
                      }
                    }
                    const target = card || el;
                    target.removeAttribute('data-amirpur-keep');
                    target.style.setProperty('display', 'none', 'important');
                    target.setAttribute('data-amirpur-hidden', 'true');
                  }
                });
              }

              function isolateContentOnly() {
                if (!document.body) return;
                injectMobileGridAndPlayerStyles();

                const searchWrapper = ensureSearchAtTop();
                const mainContent = findMainContentContainer(searchWrapper);

                if (searchWrapper) markAncestorsKeep(searchWrapper);
                if (mainContent) markAncestorsKeep(mainContent);

                Array.from(document.body.children).forEach(child => {
                  if (child === searchWrapper || child === mainContent) return;
                  if (child.hasAttribute('data-amirpur-keep')) return;
                  hide(child);
                });

                if (mainContent) {
                  mainContent.querySelectorAll(
                    'header, footer, nav, aside, [role="banner"], [role="contentinfo"], ' +
                    'ins, [id*="ad-"], [class*="advert"], [class*="ads-"], [class*="popup"]'
                  ).forEach(sub => {
                    if (sub.contains(searchWrapper) || searchWrapper?.contains(sub)) return;
                    if (sub.hasAttribute('data-amirpur-keep')) return;
                    hide(sub);
                  });

                  arrangePinnedCardsTwoPerRow(mainContent);
                  cleanWatchOrSeriesDetail(mainContent);
                  show(mainContent);
                }

                hideAdultAndRomanceItems(document.body);
              }

              if (!window.__amirpurContentOnlyStarted) {
                window.__amirpurContentOnlyStarted = true;
                isolateContentOnly();

                let scheduled = false;
                const scheduleClean = () => {
                  if (scheduled) return;
                  scheduled = true;
                  requestAnimationFrame(() => {
                    scheduled = false;
                    isolateContentOnly();
                  });
                };

                const observer = new MutationObserver(scheduleClean);
                observer.observe(document.documentElement, {
                  childList: true,
                  subtree: true
                });

                [250, 600, 1200, 2200, 3800].forEach(delay => {
                  setTimeout(isolateContentOnly, delay);
                });
              } else {
                isolateContentOnly();
              }
            })();
        """.trimIndent()

        webView.evaluateJavascript(script) {
            if (revealAfterRun) {
                mainHandler.removeCallbacks(revealRunnable)
                mainHandler.postDelayed(revealRunnable, 120)
            }
        }
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    override fun onSaveInstanceState(outState: Bundle) {
        if (::webView.isInitialized) webView.saveState(outState)
        super.onSaveInstanceState(outState)
    }

    @Deprecated("Deprecated in Android")
    override fun onBackPressed() {
        if (::webView.isInitialized && webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        mainHandler.removeCallbacks(revealRunnable)
        if (::webView.isInitialized) {
            webView.stopLoading()
            webView.loadUrl("about:blank")
            webView.clearHistory()
            webView.removeAllViews()
            webView.destroy()
        }
        super.onDestroy()
    }
}