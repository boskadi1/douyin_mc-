package com.codex.douyinmc;

public final class DouyinScripts {
    private DouyinScripts() {
    }

    static String installHelpers() {
        return """
                (() => {
                  if (window.__douyinMcInstalled) return;
                  window.__douyinMcInstalled = true;
                  window.__douyinMcSendKey = (key, code) => {
                    const target = document.activeElement || document.body || document.documentElement;
                    for (const type of ['keydown', 'keyup']) {
                      target.dispatchEvent(new KeyboardEvent(type, {
                        key, code, bubbles: true, cancelable: true
                      }));
                    }
                  };
                  window.__douyinMcClickByText = (...words) => {
                    const elements = [...document.querySelectorAll('button, [role="button"], svg, div, span')];
                    const found = elements.find((element) => {
                      const text = [
                        element.getAttribute('aria-label'),
                        element.getAttribute('title'),
                        element.textContent
                      ].filter(Boolean).join(' ');
                      return words.some((word) => text.includes(word));
                    });
                    if (found) {
                      found.click();
                      return true;
                    }
                    return false;
                  };
                })();
                """;
    }

    static String next() {
        return installHelpers() + """
                (() => {
                  if (!window.__douyinMcClickByText('下一', '下一个', '下滑')) {
                    window.__douyinMcSendKey('ArrowDown', 'ArrowDown');
                  }
                })();
                """;
    }

    static String previous() {
        return installHelpers() + """
                (() => {
                  if (!window.__douyinMcClickByText('上一', '上一个', '上滑')) {
                    window.__douyinMcSendKey('ArrowUp', 'ArrowUp');
                  }
                })();
                """;
    }

    static String playPause() {
        return installHelpers() + """
                (() => {
                  const video = document.querySelector('video');
                  if (video) {
                    if (video.paused) video.play();
                    else video.pause();
                  } else {
                    window.__douyinMcSendKey(' ', 'Space');
                  }
                })();
                """;
    }
}
