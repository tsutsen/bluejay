#!/usr/bin/env python3
"""Generate `PackData.kt` from the Lucide/Iconoir/Phosphor SVG sets.

Dev-only utility (not part of the Gradle build). Check out the three icon
repositories and point ICON_SOURCES at their parent directory:

  git clone https://github.com/lucide-icons/lucide
  git clone https://github.com/iconoir-icons/iconoir
  git clone https://github.com/phosphor-icons/core
  ICON_SOURCES=/path/to/checkouts python3 scripts/gen_icon_packs.py

Expected layout:
  $ICON_SOURCES/lucide-main/icons/*.svg
  $ICON_SOURCES/iconoir-main/icons/regular/*.svg
  $ICON_SOURCES/core-main/raw/regular/*.svg

Keep docs/ICON-PACKS.md in sync when adding a pack or refreshing the sets.
"""
import os
import re
import sys
from pathlib import Path

from svgpathtools import svg2paths2

ROOT = Path(os.environ.get('ICON_SOURCES', 'build/icon-sources'))
OUT = Path('/home/leon/Projects/bluejay/core/designsystem/src/main/java/com/tsutsen/platformplayer/core/designsystem/icon/PackData.kt')

PACKS = {
    'lucide': (ROOT / 'lucide-main/icons', 24.0, 2.0),
    'iconoir': (ROOT / 'iconoir-main/icons/regular', 24.0, 1.5),
    'phosphor': (ROOT / 'core-main/raw/regular', 256.0, 16.0),
}

# Material icon base name -> candidate pack file names, best first.
CANDS = {
    'Add': ['plus', 'add'],
    'ArrowBack': ['arrow-left', 'arrow-back', 'nav-arrow-left', 'west'],
    'ArrowDropDown': ['chevron-down', 'caret-down', 'nav-arrow-down', 'arrow-down'],
    'AutoDelete': ['trash', 'trash-2', 'delete'],
    'Backup': ['cloud-upload', 'upload-cloud', 'upload', 'arrow-up-from-line'],
    'BorderStyle': ['border-style', 'border-inner', 'selection', 'frame-corners', 'square-dashed'],
    'Brightness7': ['sun', 'sun-medium', 'brightness', 'sun-light'],
    'BrightnessAuto': ['sun-medium', 'brightness', 'sun', 'sun-light'],
    'BrightnessHigh': ['sun', 'brightness', 'sun-medium', 'sun-light'],
    'Chat': ['message-circle', 'chat-bubble', 'chat', 'chat-circle'],
    'Check': ['check', 'checkmark'],
    'CheckCircle': ['circle-check', 'check-circle', 'check-circle-2', 'checkmark-circle'],
    'ChevronLeft': ['chevron-left', 'caret-left', 'nav-arrow-left'],
    'ChevronRight': ['chevron-right', 'caret-right', 'nav-arrow-right'],
    'Close': ['x', 'xmark', 'close'],
    'ClosedCaption': ['captions', 'closed-captions-tag', 'closed-captioning'],
    'Code': ['code', 'code-2', 'code-xml', 'terminal'],
    'Contrast': ['contrast', 'circle-half', 'half-moon', 'sun-moon'],
    'Copyright': ['copyright', 'creative-commons'],
    'Dashboard': ['layout-dashboard', 'dashboard', 'gauge', 'chart-bar'],
    'Delete': ['trash', 'trash-2', 'delete'],
    'DeleteSweep': ['trash', 'trash-2', 'delete-sweep'],
    'DoneAll': ['check-check', 'double-check', 'checks'],
    'Download': ['download', 'download-simple', 'arrow-down-to-line', 'download-square'],
    'DragIndicator': ['grip-vertical', 'drag', 'drag-vertical', 'dots-six-vertical'],
    'ExpandLess': ['chevron-up', 'caret-up', 'nav-arrow-up'],
    'ExpandMore': ['chevron-down', 'caret-down', 'nav-arrow-down'],
    'Extension': ['puzzle', 'puzzle-piece'],
    'FastForward': ['fast-forward', 'fast-arrow-right', 'skip-forward'],
    'FastRewind': ['rewind', 'fast-arrow-left', 'fast-rewind'],
    'FormatSize': ['type', 'text-aa', 'text-size', 'format-size', 'text'],
    'Forward10': ['forward-10', 'fast-forward', 'fast-arrow-right', 'rotate-cw'],
    'Forward30': ['forward-30', 'fast-forward', 'fast-arrow-right', 'rotate-cw'],
    'Fullscreen': ['maximize', 'expand', 'arrows-out', 'scan'],
    'Games': ['gamepad-2', 'gamepad', 'game-controller', 'game-controller-2'],
    'Gesture': ['hand', 'drag-hand-gesture', 'cursor-pointer', 'gesture', 'pointer'],
    'GridOn': ['grid-3x3', 'view-grid', 'grid-four', 'layout-grid', 'grid-nine', 'grid'],
    'Groups': ['users', 'group', 'groups', 'users-2'],
    'Hd': ['hd', 'badge-hd', 'high-definition'],
    'History': ['history', 'clock-counter-clockwise', 'clock-rotate-right', 'clock'],
    'HistoryEdu': ['book-open', 'book', 'history-edu'],
    'Home': ['house', 'home', 'house-simple'],
    'Info': ['info', 'info-circle', 'info-i'],
    'Keyboard': ['keyboard', 'text', 'type'],
    'KeyboardArrowDown': ['chevron-down', 'caret-down', 'nav-arrow-down', 'keyboard-arrow-down', 'arrow-down'],
    'Launch': ['external-link', 'open-in-new', 'arrow-square-out', 'open-in-browser'],
    'Layers': ['layers', 'layers-2', 'stack', 'multiple-pages'],
    'LibraryBooks': ['library-big', 'library', 'books', 'book-stack', 'book'],
    'Login': ['log-in', 'sign-in', 'login', 'arrow-right-to-bracket'],
    'MenuBook': ['book-open', 'book', 'menu-book'],
    'MoreVert': ['ellipsis-vertical', 'more-vertical', 'more-vert', 'dots-three-vertical'],
    'Notifications': ['bell', 'notifications'],
    'NotificationsOff': ['bell-off', 'notifications-off', 'bell-slash'],
    'Palette': ['palette', 'color-palette'],
    'Pause': ['pause', 'pause-2'],
    'PlayArrow': ['play', 'play-arrow'],
    'PlayCircle': ['circle-play', 'play-circle', 'play-circle-2', 'play'],
    'PlaylistPlay': ['list-video', 'playlist-play', 'playlist', 'queue'],
    'Public': ['globe', 'world', 'globe-2'],
    'QueueMusic': ['queue', 'playlist', 'list-music', 'music-note'],
    'Remove': ['minus', 'remove'],
    'Reorder': ['grip-vertical', 'drag', 'arrows-up-down', 'arrows-down-up', 'reorder'],
    'Repeat': ['repeat', 'repeat-2'],
    'RepeatOne': ['repeat-1', 'repeat-once'],
    'Replay10': ['rotate-ccw', 'replay-10', 'arrow-counter-clockwise', 'clock-rotate-right', 'history'],
    'Restore': ['history', 'clock-counter-clockwise', 'arrow-counter-clockwise', 'clock-rotate-right', 'rotate-ccw', 'restore', 'refresh'],
    'RoundedCorner': ['squircle', 'rounded-corner', 'border-inner', 'selection', 'frame-corners', 'frame', 'square'],
    'RssFeed': ['rss', 'rss-simple', 'rss-feed'],
    'SaveAlt': ['download', 'download-simple', 'arrow-down-to-line', 'download-square', 'save-alt'],
    'Schedule': ['clock', 'schedule', 'clock-3'],
    'Search': ['search', 'magnifying-glass', 'search-2'],
    'Settings': ['settings', 'gear-six', 'gear', 'cog'],
    'Share': ['share-2', 'share-ios', 'share-network', 'share-android'],
    'ShortText': ['text', 'align-start-horizontal', 'align-left', 'text-aa', 'type'],
    'SkipNext': ['skip-forward', 'skip-next'],
    'SkipPrevious': ['skip-back', 'skip-prev', 'skip-previous'],
    'SmartDisplay': ['monitor-play', 'tv', 'television', 'modern-tv', 'computer'],
    'SmartToy': ['bot', 'robot', 'spark', 'sparks', 'sparkle'],
    'Speed': ['gauge', 'speedometer', 'speed', 'dashboard'],
    'SportsEsports': ['gamepad-2', 'gamepad', 'game-controller', 'game-controller-2'],
    'Star': ['star', 'star-filled', 'bright-star'],
    'StarBorder': ['star', 'star-outline', 'bright-star'],
    'StayCurrentPortrait': ['smartphone', 'smartphone-device', 'phone', 'dual-screen', 'mobile'],
    'Stop': ['square', 'stop', 'stop-circle'],
    'Subscriptions': ['playlist', 'list-video', 'subscriptions', 'newspaper', 'rss'],
    'Subtitles': ['captions', 'closed-captions-tag', 'closed-captioning'],
    'SwapVert': ['arrow-up-down', 'swap-vertical', 'data-transfer-both', 'arrows-down-up'],
    'Swipe': ['hand', 'swipe-left-gesture', 'cursor-pointer', 'move-horizontal'],
    'SwipeVertical': ['move-vertical', 'swipe-up-gesture', 'cursor-pointer', 'arrows-vertical'],
    'SystemUpdateAlt': ['refresh-cw', 'refresh', 'arrow-down-to-line', 'system-update-alt', 'download'],
    'Tab': ['panel-top', 'browser', 'layout-left', 'tab', 'layout'],
    'TextFields': ['type', 'text-aa', 'text-size', 'text'],
    'ThumbDown': ['thumbs-down', 'thumb-down'],
    'ThumbUp': ['thumbs-up', 'thumb-up'],
    'Timer': ['timer', 'clock'],
    'Upload': ['upload', 'upload-simple', 'arrow-up-from-line', 'upload-square'],
    'VerticalAlignBottom': ['align-end-vertical', 'align-bottom', 'align-bottom-box', 'arrow-down-to-line'],
    'VideoCall': ['video', 'video-camera', 'camera-video', 'video-call'],
    'VideoLibrary': ['library', 'film', 'media-video-list', 'film-strip', 'video-library'],
    'Visibility': ['eye', 'visibility'],
    'VisibilityOff': ['eye-off', 'eye-closed', 'eye-slash'],
    'VolumeDown': ['volume-1', 'speaker-low', 'sound-low', 'volume-down'],
    'VolumeUp': ['volume-2', 'speaker-high', 'sound-high', 'volume-up'],
    'WebStories': ['newspaper', 'web-stories', 'journal', 'layout-grid', 'panels-top-left'],
    'download': ['download', 'download-simple'],
    'dual_screen': ['dual-screen', 'horizontal-split', 'vertical-split', 'panels-top-left', 'devices'],
    'splitscreen_bottom': ['panel-bottom', 'split-vertical', 'vertical-split', 'layout-bottom'],
    'touch_double': ['pointer', 'cursor-pointer', 'hand', 'touch-double'],
    'touch_long': ['pointer', 'cursor-pointer', 'hand', 'touch-long'],
    'video_template': ['layout-template', 'video-template', 'panels-top-left', 'browser', 'page'],
}


def snake(name: str) -> str:
    s = re.sub(r'([a-z0-9])([A-Z])', r'\1-\2', name)
    s = re.sub(r'([A-Z]+)([A-Z][a-z])', r'\1-\2', s)
    s = re.sub(r'([A-Za-z])(\d)', r'\1-\2', s)
    return s.lower()


def parse_num(v, default=0.0):
    if v is None:
        return default
    try:
        return float(re.sub(r'[^0-9.\-]', '', str(v)))
    except ValueError:
        return default


def color_is_visible(v):
    return v is not None and v.strip().lower() not in ('none', 'transparent', '')


def icon_paths(svg_file: Path, default_stroke: float):
    paths, attrs, root = svg2paths2(str(svg_file))
    root_stroke = root.get('stroke')
    root_fill = root.get('fill')
    root_width = parse_num(root.get('stroke-width'), default_stroke)
    out = []
    for p, a in zip(paths, attrs):
        stroke = a.get('stroke', root_stroke)
        fill = a.get('fill', root_fill)
        has_stroke = color_is_visible(stroke)
        has_fill = color_is_visible(fill)
        if not has_stroke and not has_fill:
            continue
        d = p.d()
        if not d:
            continue
        width = parse_num(a.get('stroke-width'), root_width) if has_stroke else 0.0
        out.append((d, has_fill, has_stroke, width))
    return out


def kotlin_escape(s: str) -> str:
    return s.replace('\\', '\\\\').replace('"', '\\"')


def main():
    used = {}
    src = Path('/home/leon/Projects/bluejay/core/designsystem/src/main/java/com/tsutsen/platformplayer/core/designsystem/icon/SymbolGlyphs.kt').read_text()
    base_names = sorted({k.split('.')[-1] for k in re.findall(r'"([^"]+)" to SymbolGlyph', src)})

    pack_entries = {}
    for pack, (folder, viewport, default_stroke) in PACKS.items():
        names = {p.stem for p in folder.glob('*.svg')}
        entries = {}
        missing = []
        for base in base_names:
            candidates = CANDS.get(base, []) + [snake(base)]
            hit = next((c for c in candidates if c in names), None)
            if hit is None:
                missing.append(base)
                continue
            entries[base] = icon_paths(folder / f'{hit}.svg', default_stroke)
        pack_entries[pack] = entries
        print(f'{pack}: {len(entries)}/{len(base_names)}; missing: {", ".join(missing)}')

    lines = [
        'package com.tsutsen.platformplayer.core.designsystem.icon',
        '',
        '/** One SVG path inside a stroke icon pack. Widths are in viewport units. */',
        'internal data class PackPath(',
        '    val data: String,',
        '    val fill: Boolean = false,',
        '    val stroke: Boolean = false,',
        '    val strokeWidth: Float = 0f,',
        ')',
        '',
        '/** A generated pack: viewport size, stock stroke width and icon paths. */',
        'internal data class PackData(',
        '    val viewport: Float,',
        '    val defaultStroke: Float,',
        '    val icons: Map<String, List<PackPath>>,',
        ')',
        '',
    ]
    for pack, entries in pack_entries.items():
        cap = pack.capitalize()
        lines.append(f'internal val {cap}PackData: PackData =')
        lines.append('    PackData(')
        lines.append(f'        viewport = {PACKS[pack][1]:g}f,')
        lines.append(f'        defaultStroke = {PACKS[pack][2]:g}f,')
        lines.append('        icons =')
        lines.append('            mapOf(')
        for base in sorted(entries):
            paths = entries[base]
            lines.append(f'                "{base}" to')
            lines.append('                    listOf(')
            for d, fill, stroke, width in paths:
                lines.append(
                    f'                        PackPath('
                    f'"{kotlin_escape(d)}", fill = {str(fill).lower()}, '
                    f'stroke = {str(stroke).lower()}, strokeWidth = {width:g}f),'
                )
            lines.append('                    ),')
        lines.append('            ),')
        lines.append('    )')
        lines.append('')
    OUT.write_text('\n'.join(lines) + '\n')
    print('wrote', OUT)


if __name__ == '__main__':
    main()
