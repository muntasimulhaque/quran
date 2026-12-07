# The mark's generator: the app's drawing lives once here and every surface
# that carries it is regenerated from it, so every surface shows one drawing
# drawn once, never its own drifting copy.
#
# Run from the repository with a Python that has Pillow, on the owner's
# machine only; the build does not depend on it an inch:
#   python tools/icons/forge.py preview   # comparison sheets into TEMP
#   python tools/icons/forge.py emit      # writes the repo's surface files
#
# emit writes: app/src/main/res/drawable/ic_launcher_foreground.xml and
# ic_launcher_monochrome.xml, ic_shortcut_mark.xml, the five mipmap legacy
# tiles, ic_share_mark and ic_book_mark at mdpi through xxxhdpi,
# play-store/icon-512.png, and play-store/mark.png, the transparent mark the
# store cover composites.
# The icon is rebuilt in the cover's three tones: the paper, the night's gold,
# and the ultramarine field. The drawing is the owner's reference; 1.1
# moved only its tones and the tiles' span, and the foot's air was opened
# along the plank without moving the foot tip, the crossing, or the book
# (owner decision, 1.2).
# The feature graphic is not drawn here: it is `tools graphic`, which draws
# it from the content database (owner decision, 24.3).
# The drawing traces the owner's reference set: the pages are sail arcs
# diving into a spine that ends at the V where the two pages meet, each
# plank folds onto the page's outer edge, and each lower end meets the
# closing arc at one shared foot tip.

import math, os, sys
from PIL import Image, ImageDraw, ImageFont

# The repository, from this file: tools/icons/forge.py -> the root.
ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))

INK   = (41, 38, 34)      # #292622
GOLD  = (133, 110, 24)    # #856E18
PAPER = (251, 249, 244)   # #FBF9F4
LAPIS = (31, 61, 118)     # #1F3D76
NIGHT_GOLD = (220, 184, 112)  # #DCB870, the night page's gold
MUTED = (93, 90, 85)      # #5D5A55
WHITE = (255, 255, 255)

# The icon's ground, its line, and its stand, for every surface that carries
# the mark in the cover's palette: the launcher's layers, the legacy tiles,
# the store icon, and the transparent mark the feature graphic composites.
# The shape is the drawing it has always been; only the three materials are
# the icon's own. The field is the action color the app was measured into,
# 22.1's ultramarine, 10.0:1 against the paper the book wears; the stand is
# the night page's gold, 5.6:1 on that field, where the day gold on lapis is
# 2.1:1 and reads as a shadow. The share card keeps the ink, because the card
# is paper and a lapis field on its foot would shout; the ground decides the
# ink, the way the theme's lapis has its own night tone (owner decision, 1.1).
# The book is solid: filled in its own line, with the stand left as line art.
# A name the Quran bears is the light, and a lit book on a drawn stand is what
# the fill says; the outline's book closed up at 32 px and under, where the
# launcher shows it, and the solid shape reads at every size. The silhouette
# does not move, because the fill runs under the line that already drew its
# edge. The paper is the app's one white and not a purer one: 10.0:1 on the
# field where pure white is 10.6:1, a difference no eye finds on lapis, and its
# warmth sits with the gold. The share card and the shortcut door keep the
# outline, because a paper fill cannot be lit on paper (owner decision, 2.3).
ICON_FIELD = LAPIS
ICON_LINE  = PAPER
ICON_STAND = NIGHT_GOLD

# ------------------------------------------------------------ trace geometry
AX_X, AX_Y = 85.5, 98.5
S_FG   = 0.415
# The standalone drawing's own hand: the mark at 210 px carries the icon's
# weight and the icon's air, so the card and the icon are one drawing seen at
# two sizes, not two weights of the same drawing.
STROKE = 3.0
HALO   = 1.4
# The icon's own line, in trace units, separate from the standalone
# drawing's STROKE: one measure for the launcher's layers and the store icon,
# with the two smallest legacy tiles taking their own optical weight below.
# The launcher vector had been taking STROKE as canvas units, 2.4 times
# heavier than the rasters' STROKE * S_FG, which is why the icon's line
# became its own measure (owner decision, 11.6). Its three tones are the
# cover's, decided beside ICON_FIELD (owner decision, 1.1).
# The line weight. 2.6 was the drawing's own hand and read well at 512, but
# the adaptive icon's canvas is rasterized at 72 dp at the smallest launcher
# size, where 2.6 units is 0.72 px. 3.2 lifts it to 0.89 px and the stand
# still thins and grays; 3.8 is the shipped step at 1.05 px, one clean pixel,
# and it keeps the air between the book and the stand that 4.4 tightens
# (owner decision, 15.5; the 3.2 step was 11.6).
STROKE_ICON = 3.8
# The air around the book: the field's stroke that keeps the stand's line
# clear of the page's edge, so the two never touch. 1.9 left the mark reading
# as a diagram of two parts; 1.4 seats the book in its stand as one object,
# and it stays 1.4 when the line grows, which seats it tighter still (owner
# decision, 11.6).
HALO_ICON   = 1.4
STROKE_CANVAS = STROKE_ICON * S_FG
HALO_CANVAS   = (STROKE_ICON + 2 * HALO_ICON) * S_FG
# The store and legacy tiles put the mark at 70 percent of the tile. The
# previous 64 percent left the drawing quieter than the adaptive foreground,
# whose visible book fills about 66 percent of the 72 dp viewport; 64 is the
# one step that reaches that presence without crowding a mask. 70 is the step
# the cover's palette asks for: a light line on a dark field reads a shade
# lighter than the same line on paper, and the air it spends is the tile's
# own, not a mask's (owner decision, 22.9, moved to 70 in 1.1).
ICON_SPAN = 0.70

PAGE_N   = (85.5, 63.2)
PAGE_P   = (56.5, 52.15)
PAGE_E1  = (39.6, 57.4)
PAGE_E2  = (38.6, 101.4)
PAGE_J   = (85.5, 113.7)

CROSS     = (85.5, 128.9)   # where the two planks cross
# The foot is one point, not two. The leg used to end at (143.8, 148.8) and
# the closing sweep at (28.5, 149.0): 1.2 trace units apart, which is half
# the line's own width, so each round cap poked a small beak past the joint
# and the mark grew a spur at both feet. Both strokes now stop where their
# centerlines cross, and the corner stays (owner report, 11.6: the feet session).
FOOT_TIP  = (28.354, 148.406)
PLANK_END = (2 * AX_X - FOOT_TIP[0], FOOT_TIP[1])   # the mirrored foot's corner
# The foot's air. The closing sweep used to leave the plank at (54.15,
# 118.25), and the narrow opening read as one joined gold mass at the
# smallest tiles. Moving the origin and the first control point 6.0 units
# along the plank opens that space; the foot tip, the crossing, and the
# overall silhouette stay put, and the book is untouched (owner decision, 1.2).
WEDGE_O   = (54.15 - 6.0, 118.25 - 6.0 / 2.93)
# the closing sweep lands on the plank's own tip, so each foot is one clean
# tapered face with no open mouth: the sliver between arc and leg was the
# only spot of the mark that turned to mud at home-screen sizes
WEDGE_C1  = (44.0 - 6.0, 126.0 - 6.0 / 2.93)
WEDGE_C2  = (25.6, 137.4)
WEDGE_F   = FOOT_TIP

ARM_P_F, BAR_P_F = 3.0, 4.6
RING_F, JUNC_F   = 3.0, 1.2
CAP_TIP_X, CAP_BACK_X = 39.35, 35.6

# ---------------------------------------------------------------------- math
def norm(v):
    l = math.hypot(*v)
    return (v[0] / l, v[1] / l) if l else (0.0, 0.0)

def line_dir(p0, p1):
    return norm((p1[0] - p0[0], p1[1] - p0[1]))

def line_ix(p0, d0, p1, d1):
    t = ((p1[0] - p0[0]) * d1[1] - (p1[1] - p0[1]) * d1[0]) / (d0[0] * d1[1] - d0[1] * d1[0])
    return (p0[0] + d0[0] * t, p0[1] + d0[1] * t)

def _perps(d):
    return ((-d[1], d[0]), (d[1], -d[0]))

def fillet(V, A, B, r):
    d1 = line_dir(A, V)
    d2 = line_dir(V, B)
    cosang = max(-1.0, min(1.0, d1[0] * d2[0] + d1[1] * d2[1]))
    turn = 180 - math.degrees(math.acos(cosang))
    d = r / math.tan(math.radians(turn / 2))
    t1 = (V[0] - d1[0] * d, V[1] - d1[1] * d)
    t2 = (V[0] + d2[0] * d, V[1] + d2[1] * d)
    # the center lies at distance r from each line, on the perpendicular at the
    # tangent point: solve t1 + n1*x = t2 + n2*y and take the right-sign pair
    b0 = t2[0] - t1[0]; b1 = t2[1] - t1[1]
    for n1 in _perps(d1):
        for n2 in _perps(d2):
            det = -n1[0]*n2[1] + n1[1]*n2[0]     # cross(n1, n2)
            if abs(det) < 1e-9:
                continue
            x = (n2[0]*b1 - b0*n2[1]) / det
            y = (n1[0]*b1 - n1[1]*b0) / det
            if abs(abs(x) - r) > 1e-6:
                continue
            c = (t1[0] + n1[0]*x, t1[1] + n1[1]*x)
            if abs(math.hypot(c[0]-t2[0], c[1]-t2[1]) - r) < 1e-5:
                return t1, c, t2, d1, d2
    raise ValueError('no fillet center found; lines nearly parallel')

def arc_cubics(c, t1, t2, d1, d2, tol=0.2):
    """circular arc about c from t1 to t2 made tangent to d1 at t1 and d2 at t2."""
    r = math.hypot(t1[0] - c[0], t1[1] - c[1])
    a1 = math.atan2(t1[1] - c[1], t1[0] - c[0])
    a2 = math.atan2(t2[1] - c[1], t2[0] - c[0])
    tw = a2 - a1
    while tw > math.pi: tw -= 2 * math.pi
    while tw <= -math.pi: tw += 2 * math.pi
    sgn = 1.0 if tw > 0 else -1.0
    n = 1
    while r * (4 / 3 * math.tan(abs(tw) / (4 * n)))**3 / 27 > tol and n < 4:
        n += 1
    segs = []
    a_prev = a1
    for i in range(1, n + 1):
        a_i = a1 + tw * i / n
        p0 = (c[0] + r * math.cos(a_prev), c[1] + r * math.sin(a_prev))
        p1 = (c[0] + r * math.cos(a_i), c[1] + r * math.sin(a_i))
        k = 4.0 / 3.0 * math.tan(abs(tw) / (4 * n)) * r
        tx0, ty0 = -math.sin(a_prev) * sgn, math.cos(a_prev) * sgn
        tx1, ty1 = -math.sin(a_i) * sgn, math.cos(a_i) * sgn
        segs.append(('C', (p0[0] + tx0 * k, p0[1] + ty0 * k), (p1[0] - tx1 * k, p1[1] - ty1 * k), p1))
        a_prev = a_i
    return segs

def cub_pts(p0, c1, c2, p1, n):
    out = []
    for i in range(1, n + 1):
        t = i / n; mt = 1 - t
        out.append((mt**3 * p0[0] + 3 * mt * mt * t * c1[0] + 3 * mt * t * t * c2[0] + t**3 * p1[0],
                    mt**3 * p0[1] + 3 * mt * mt * t * c1[1] + 3 * mt * t * t * c2[1] + t**3 * p1[1]))
    return out

# ---------------------------------------------------------------------- paths
def mirp(p):
    return (2 * AX_X - p[0], p[1])

def mir_segs(segs):
    out = []
    for s in segs:
        if s[0] == 'Z':
            out.append(s)
        elif s[0] == 'C':
            out.append(('C', mirp(s[1]), mirp(s[2]), mirp(s[3])))
        else:
            out.append((s[0], mirp(s[1])))
    return out

def page():
    d_edge = line_dir(PAGE_E1, PAGE_E2)
    d_bot  = line_dir(PAGE_E2, PAGE_J)
    t1E2, cE2, t2E2, _, _ = fillet(PAGE_E2, PAGE_E1, PAGE_J, RING_F)
    t1J, cJ, t2J, _, _ = fillet(PAGE_J, PAGE_E2, (85.5, PAGE_J[1] - 44.0), JUNC_F)
    P = [('M', PAGE_N)]
    P += [('C', (75.5, 54.2), (64.0, 52.05), PAGE_P)]
    # the sail cubic flows straight into the edge's own direction at the top
    # corner: tangent continuous by construction, so the outline never kinks
    c2top = (PAGE_E1[0] - d_edge[0]*5.2, PAGE_E1[1] - d_edge[1]*5.2)
    P += [('C', (49.5, 52.2), c2top, PAGE_E1)]
    P += [('L', t1E2)]
    P += arc_cubics(cE2, t1E2, t2E2, d_edge, d_bot)
    P += [('C', (54.0, 104.4), (73.5, 109.4), t1J)]
    P += arc_cubics(cJ, t1J, t2J, d_bot, (0.0, -1.0))
    P += [('L', PAGE_N), ('Z', None)]
    return P

def plank():
    bar_dir   = line_dir((30.5, 64.0), (28.6, 109.2))
    plank_dir = norm((2.93, 1.0))
    capd      = (-1.0, 0.0)
    v1 = line_ix((CAP_BACK_X, 61.8), capd, (30.5, 64.0), bar_dir)
    t1a, c1, t2a, _, _ = fillet(v1, (CAP_TIP_X, 61.8), (v1[0] + bar_dir[0] * 10, v1[1] + bar_dir[1] * 10), ARM_P_F)
    v2 = line_ix((30.5, 64.0), bar_dir, CROSS, plank_dir)
    t1b, c2, t2b, _, _ = fillet(v2, (v1[0] + bar_dir[0] * 10, v1[1] + bar_dir[1] * 10),
                                   (v2[0] + plank_dir[0] * 10, v2[1] + plank_dir[1] * 10), BAR_P_F)
    S_ = [('M', (CAP_TIP_X, 61.8))]
    S_ += [('L', t1a)]
    S_ += arc_cubics(c1, t1a, t2a, capd, bar_dir)
    S_ += [('L', t1b)]
    S_ += arc_cubics(c2, t1b, t2b, bar_dir, plank_dir)
    S_ += [('L', PLANK_END)]
    return S_

def wedge_arc():
    # the face's closing sweep: it leaves the plank's upper line past the
    # knee and closes into the leg's own tip, so the mouth is shut
    return [('M', WEDGE_O), ('C', WEDGE_C1, WEDGE_C2, WEDGE_F)]

def cap_redraw():
    return [('M', (CAP_TIP_X, 61.8)), ('L', (CAP_BACK_X, 61.8))]

# silhouette helpers ---------------------------------------------------------
def reverse_segs(segs):
    walks = []
    cur = segs[0][1]
    for s in segs[1:]:
        if s[0] == 'C':
            walks.append(('C', cur, (s[1], s[2]), s[3]))
            cur = s[3]
        elif s[0] == 'L':
            walks.append(('L', cur, s[1]))
            cur = s[1]
        else:
            break
    out = [('M', cur)]
    for w in reversed(walks):
        if w[0] == 'L':
            out.append(('L', w[1]))
        else:
            out.append(('C', w[2][1], w[2][0], w[1]))
    return out

def book_silhouette():
    body = page()[:-2]  # M(N) .. J fillet exit at t2J
    b2 = body + [('Z', None)]
    mb = mir_segs(b2)
    m_rev = reverse_segs(mb)     # M at the mirrored walk's end
    out = [('M', body[0][1])]
    out += body[1:-0] if False else body[1:]
    # drop m_rev's 'M' and the trailing Z, then close at the start point
    m_rev2 = [s for s in m_rev if s[0] != 'Z'][1:]
    out += m_rev2
    out.append(('Z', None))
    return out

def wedge_face_pts():
    pts = [CROSS, WEDGE_O]
    pts += cub_pts(WEDGE_O, WEDGE_C1, WEDGE_C2, WEDGE_F, 24)
    pts += [CROSS]
    return pts

# ------------------------------------------------------------- flatten / RDP
def flatten(path, step=40):
    pts = []; cur = None
    for seg in path:
        k = seg[0]
        if k == 'M':
            cur = seg[1]; pts.append(cur)
        elif k == 'L':
            a, b = cur, seg[1]
            n = max(2, int(math.dist(a, b) * step))
            for i in range(1, n + 1):
                t = i / n
                pts.append((a[0] + (b[0]-a[0])*t, a[1] + (b[1]-a[1])*t))
            cur = b
        elif k == 'C':
            p0 = cur; c1, c2, p1 = seg[1], seg[2], seg[3]
            pts += cub_pts(p0, c1, c2, p1, step)
            cur = p1
    return pts

def as_pts(x, step=40):
    """accept segments or a polyline."""
    if x and isinstance(x[0][0], str):
        return flatten(x, step)
    return list(x)

def pt_line_dist(p, a, b):
    if math.dist(a, b) < 1e-9:
        return math.dist(p, a)
    return abs((p[0]-a[0])*(b[1]-a[1]) - (p[1]-a[1])*(b[0]-a[0])) / math.dist(a, b)

def rdp(pts, eps):
    if len(pts) < 3:
        return pts[:]
    dmax, idx = 0.0, 0
    for i in range(1, len(pts) - 1):
        d = pt_line_dist(pts[i], pts[0], pts[-1])
        if d > dmax:
            dmax, idx = d, i
    if dmax <= eps:
        return [pts[0], pts[-1]]
    left = rdp(pts[:idx+1], eps)
    right = rdp(pts[idx:], eps)
    return left[:-1] + right

def resample(pts, every):
    out = pts[:1]
    for p in pts[1:]:
        if math.dist(p, out[-1]) >= every:
            out.append(p)
    if math.dist(pts[-1], out[-1]) > 0.06:
        out.append(pts[-1])
    return out

def _dir_at(pts, i):
    a = pts[max(0, i - 1)]; b = pts[min(len(pts) - 1, i + 1)]
    return norm((b[0]-a[0], b[1]-a[1]))

def band_outline(pts, half, cap_pts=10):
    pts = resample(pts, 1.4)
    n = len(pts)
    left, right = [], []
    for i, p in enumerate(pts):
        d = _dir_at(pts, i)
        left.append((p[0] - d[1] * half, p[1] + d[0] * half))
        right.append((p[0] + d[1] * half, p[1] - d[0] * half))
    d0 = _dir_at(pts, 0); d1 = _dir_at(pts, n - 1)
    capE = []
    base = math.atan2(d1[1], d1[0])
    for a in range(cap_pts + 1):
        ang = base + math.pi + math.pi * a / cap_pts
        capE.append((pts[n-1][0] + half * math.cos(ang), pts[n-1][1] + half * math.sin(ang)))
    capS = []
    base = math.atan2(d0[1], d0[0])
    for a in range(cap_pts + 1):
        ang = base + math.pi * a / cap_pts
        capS.append((pts[0][0] + half * math.cos(ang), pts[0][1] + half * math.sin(ang)))
    return right + capE + left[::-1] + capS

# ---------------------------------------------------------------- svg strings
def fmt(v):
    s = f'{v:.3f}'.rstrip('0').rstrip('.')
    return '0' if s in ('', '-0') else s

def tr(p, scale, cx, cy):
    return (cx + (p[0]-AX_X)*scale, cy + (p[1]-AX_Y)*scale)

def svg_segs(segs, scale, cx, cy):
    out = []
    for s in segs:
        if s[0] == 'C':
            a = tr(s[1], scale, cx, cy); b = tr(s[2], scale, cx, cy); e = tr(s[3], scale, cx, cy)
            out.append('C' + fmt(a[0])+','+fmt(a[1]) + ' ' + fmt(b[0])+','+fmt(b[1]) + ' ' + fmt(e[0])+','+fmt(e[1]))
        elif s[0] == 'L':
            p = tr(s[1], scale, cx, cy)
            out.append('L' + fmt(p[0])+','+fmt(p[1]))
        elif s[0] == 'M':
            p = tr(s[1], scale, cx, cy)
            out.append('M' + fmt(p[0])+','+fmt(p[1]))
        elif s[0] == 'Z':
            out.append('Z')
    return ' '.join(out)

def svg_poly(pts, scale, cx, cy, close=True):
    s = [fmt(tr(p, scale, cx, cy)[0]) + ',' + fmt(tr(p, scale, cx, cy)[1]) for p in pts]
    return 'M' + ' L'.join(s) + (' Z' if close else '')

# ------------------------------------------------------------------ fg layers
def fg_pieces():
    pl = plank(); pm = mir_segs(pl)
    wa = wedge_arc(); wb = mir_segs(wa)
    pc = page(); pcM = mir_segs(pc)
    ca = cap_redraw(); cb = mir_segs(ca)
    return dict(pl=pl, pm=pm, wa=wa, wb=wb, pc=pc, pcM=pcM, ca=ca, cb=cb)

# The themed silhouette's own weights: the band's half width, the clean
# negative space around the book, and the polygon tolerance of the stand.
# The old cutout was an offset of a densely sampled silhouette, which left a
# 41 KB path of stair steps and hairlines down the book's edges. A clean
# scaled copy of the book's own cubics keeps the same air at 24 dp and reads
# as one shape at every size (owner decision, 22.9).
MONO_BAND = 7.6
MONO_CUT_SCALE = 1.18
MONO_CUT_CENTER = (AX_X, 100.0)
MONO_BAND_RDP = 0.12

def scale_trace_path(segs, factor, center):
    """Scale every move, line, and cubic about center, preserving closes."""
    cx, cy = center
    def scaled(p):
        return (cx + (p[0] - cx) * factor, cy + (p[1] - cy) * factor)
    out = []
    for seg in segs:
        if seg[0] == 'C':
            out.append(('C', scaled(seg[1]), scaled(seg[2]), scaled(seg[3])))
        elif seg[0] in ('M', 'L'):
            out.append((seg[0], scaled(seg[1])))
        else:
            out.append(seg)
    return out

def mono_shapes():
    p = fg_pieces()
    cla = as_pts(p['pl'], 60)
    bandA = rdp(band_outline(cla, MONO_BAND), MONO_BAND_RDP)
    bandB = rdp(
        band_outline([mirp(x) for x in cla], MONO_BAND),
        MONO_BAND_RDP,
    )
    cut_segs = scale_trace_path(
        book_silhouette(),
        MONO_CUT_SCALE,
        MONO_CUT_CENTER,
    )
    # The raster fill still needs points; the vector keeps the clean cubics.
    cut = as_pts(cut_segs, 60)
    faceL = wedge_face_pts()
    faceR = [mirp(x) for x in faceL]
    book = as_pts(book_silhouette(), 40)
    return dict(
        bandA=bandA,
        bandB=bandB,
        cut=cut,
        cut_segs=cut_segs,
        faceL=faceL,
        faceR=faceR,
        book=book,
    )

def mono_pathdata():
    d = mono_shapes()
    scale, cx, cy = S_FG, 54.0, 54.0
    bandA = svg_poly(d['bandA'], scale, cx, cy) + ' ' + svg_segs(d['cut_segs'], scale, cx, cy)
    bandB = svg_poly(d['bandB'], scale, cx, cy) + ' ' + svg_segs(d['cut_segs'], scale, cx, cy)
    faces = svg_poly(d['faceL'], scale, cx, cy) + ' ' + svg_poly(d['faceR'], scale, cx, cy)
    book  = svg_segs(book_silhouette(), scale, cx, cy)
    return bandA, bandB, faces, book

def fg_xml(note):
    return mark_xml(note, 108, S_FG, 54.0, 54.0, STROKE_CANVAS, HALO_CANVAS, solid_book=True)


def mark_xml(note, dp, scale, cx, cy, stroke, halo_w,
             line='@color/icon_line', stand='@color/icon_stand', ground='@color/icon_background',
             solid_book=False):
    """The same mark on any canvas: the launcher's 108 dp and the shortcut
    door's 48 dp are one drawing at two scales, never two drawings.
    [solid_book] fills the book in its own line, the launcher's lit book; the
    shortcut door stands on paper and keeps the outline."""
    p = fg_pieces()
    parts = []
    def P(fill, stroke_c, sw, data):
        attrs = []
        if fill: attrs.append('android:fillColor="%s"' % fill)
        if stroke_c:
            attrs.append('android:strokeColor="%s" android:strokeWidth="%s" '
                         'android:strokeLineJoin="round" android:strokeLineCap="round"'
                         % (stroke_c, fmt(sw)))
        attrs.append('android:pathData="%s"' % data)
        return '    <path\n        ' + '\n        '.join(attrs) + ' />'
    for k in ('pl', 'pm', 'wa', 'wb'):
        parts.append(P(None, stand, stroke, svg_segs(p[k], scale, cx, cy)))
    for k in ('pc', 'pcM'):
        parts.append(P(ground, ground, halo_w, svg_segs(p[k], scale, cx, cy)))
    # the plank's cap, between the air and the book's line: the gold meets the
    # line's edge and never crosses it (owner report, 1.1)
    for k in ('ca', 'cb'):
        parts.append(P(None, stand, stroke, svg_segs(p[k], scale, cx, cy)))
    for k in ('pc', 'pcM'):
        parts.append(P(line if solid_book else ground, line, stroke, svg_segs(p[k], scale, cx, cy)))
    body = '\n'.join(parts)
    return ('<?xml version="1.0" encoding="utf-8"?>\n'
            '<!--\n  ' + note + '\n-->\n'
            '<vector xmlns:android="http://schemas.android.com/apk/res/android"\n'
            '    android:width="%ddp" android:height="%ddp"\n'
            '    android:viewportWidth="%d" android:viewportHeight="%d">\n' % (dp, dp, dp, dp)
            + body + '\n</vector>\n')

def mono_xml(note):
    bandA, bandB, faces, book = mono_pathdata()
    parts = []
    for d in (bandA, bandB):
        parts.append('    <path\n        android:fillColor="#000000"\n        android:fillType="evenOdd"\n        android:pathData="%s" />' % d)
    parts.append('    <path\n        android:fillColor="#000000"\n        android:pathData="%s" />' % faces)
    parts.append('    <path\n        android:fillColor="#000000"\n        android:pathData="%s" />' % book)
    return ('<?xml version="1.0" encoding="utf-8"?>\n'
            '<!--\n  ' + note + '\n-->\n'
            '<vector xmlns:android="http://schemas.android.com/apk/res/android"\n'
            '    android:width="108dp" android:height="108dp"\n'
            '    android:viewportWidth="108" android:viewportHeight="108">\n'
            + '\n'.join(parts) + '\n</vector>\n')

# ------------------------------------------------------------------- rasters
SS = 4

def stroke_pts(draw, pts, color, width_px, cap=True):
    if len(pts) > 1:
        draw.line(pts, fill=color, width=width_px, joint='curve')
        if cap:
            r = width_px / 2
            for e in (pts[0], pts[-1]):
                draw.ellipse([e[0] - r, e[1] - r, e[0] + r, e[1] + r], fill=color)

def stroke_icon_pts(draw, pts, color, width_px, cap=True):
    """Draw the icon's own line with explicit round joins and caps.

    Pillow's joint='curve' samples a dense joint path, and on the page's
    long shallow arcs that sampling left light notches and hairlines in the
    finished tile. Circles at the joins keep the line's one weight and give
    the curves a clean edge at every size (owner decision, 22.9).
    """
    if len(pts) <= 1:
        return
    draw.line(pts, fill=color, width=width_px)
    radius = width_px / 2
    joins = pts if cap else pts[1:-1]
    for x, y in joins:
        draw.ellipse(
            [x - radius, y - radius, x + radius, y + radius],
            fill=color,
        )

def fill_pts(draw, pts, color):
    if len(pts) > 2:
        draw.polygon(pts, fill=color)

def raster_canvas(size, ss=SS):
    return Image.new('RGBA', (size*ss, size*ss), (0, 0, 0, 0))

def draw_fg(im, scale, cx, cy, ss=SS, dy=0.0, stroke=None, halo=None, stand=None,
            line=None, field=None):
    """draw the full fg layer set on any canvas; the icon's surfaces pass the
    icon's own weight and three tones, and everything else takes the drawing's
    own. [line] is the book's fill and stroke, and [field] the air around it,
    which on the icon is the tile's ground."""
    stroke = STROKE if stroke is None else stroke
    halo = HALO if halo is None else halo
    stand = GOLD if stand is None else stand
    line = INK if line is None else line
    field = PAPER if field is None else field
    p = fg_pieces()
    dr = ImageDraw.Draw(im)
    halo_w = stroke + 2 * halo
    def m(raw, off=0.0):
        return [(cx + (q[0]-AX_X)*scale*ss, cy + (q[1]-AX_Y+off)*scale*ss) for q in as_pts(raw, 60)]
    lw = stroke * scale * ss
    for k in ('pl', 'pm', 'wa', 'wb'):
        stroke_icon_pts(dr, m(p[k]), stand, max(1, round(lw)))
    for k in ('pc', 'pcM'):
        pts = m(p[k]); fill_pts(dr, pts, field); stroke_icon_pts(dr, pts, field, max(1, round(halo_w*scale*ss)))
    # The plank's cap is drawn after the air and before the book's line, so the
    # gold runs up to the line and stops at its edge. Drawn last it lay a
    # sliver over the paper on both sides, which at 512 is a gold nick in the
    # white; drawn before the air it stopped short and left a hairline of
    # field (owner report, 1.1).
    for k in ('ca', 'cb'):
        stroke_icon_pts(dr, m(p[k]), stand, max(1, round(lw)))
    for k in ('pc', 'pcM'):
        pts = m(p[k]); fill_pts(dr, pts, line); stroke_icon_pts(dr, pts, line, max(1, round(lw)))
    return im

def draw_mono(im, scale, cx, cy, ycen, ss=SS, color=WHITE):
    d = mono_shapes()
    dr = ImageDraw.Draw(im)
    def m(raw):
        return [(cx + (q[0]-AX_X)*scale*ss, cy + (q[1]-ycen)*scale*ss) for q in raw]
    cut = m(d['cut'])
    empty = (0, 0, 0, 0)
    for k in ('bandA', 'bandB'):
        fill_pts(dr, m(d[k]), color)
        fill_pts(dr, cut, empty)
    for k in ('faceL', 'faceR'):
        fill_pts(dr, m(d[k]), color)
    fill_pts(dr, m(d['book']), color)
    return im

def trace_bbox(items):
    xs, ys = [], []
    for it in items:
        for p in as_pts(it, 40):
            xs.append(p[0]); ys.append(p[1])
    return min(xs), min(ys), max(xs), max(ys)

def paper_bg(im, color=PAPER):
    d = ImageDraw.Draw(im)
    w, h = im.size
    opaque = (color[0], color[1], color[2], 255)
    d.rectangle([0, 0, w, h], fill=opaque)
    return im

# ------------------------------------------------------------------- surfaces
def fit_for(item_lists, box, span_w=None, ycen=None):
    """scale + offsets so the items' ink bbox centered lands on box center."""
    x0, y0, x1, y1 = trace_bbox(item_lists)
    w = x1 - x0; h = y1 - y0
    if span_w:
        scale = span_w / w
    else:
        scale = min(2*box[2] / w, 2*box[3] / h)
    if ycen is None:
        ycen = (y0 + y1) / 2
    return scale, (x0+x1)/2, ycen

def render_store(size=512, out=None, ss=4):
    im = raster_canvas(size, ss)
    p = fg_pieces()
    ids = [p[k] for k in ('pl', 'pm', 'wa', 'wb', 'pc', 'pcM')]
    scale, xc, yc = fit_for(ids, None, span_w=size*ICON_SPAN)
    paper_bg(im, ICON_FIELD)
    draw_fg(im, scale, size/2*ss - (xc-AX_X)*scale*ss, size/2*ss + (AX_Y - yc)*scale*ss, ss,
            stroke=STROKE_ICON, halo=HALO_ICON, stand=ICON_STAND, line=ICON_LINE, field=ICON_FIELD)
    result = im.convert('RGBA').resize((size, size), Image.LANCZOS)
    if out:
        result.save(out)
    return result

def mark_png(size=512, out=None, ss=4):
    """The mark alone on a transparent canvas, for the store cover.

    The graphic used to read the store icon back and turn its luminance into
    alpha, which worked while the icon was ink on paper. The cover's palette
    is a dark field, and a dark field keys as a solid block, so the graphic
    takes the drawing itself: the same paths, the same weight, the same two
    tones, with only the field left out. The air the paper halo holds around
    the pages stays air here, erased from the stand behind them, so the mark
    on the cover is the mark on the launcher (owner decision, 1.1).
    """
    S = size*ss
    p = fg_pieces()
    ids = [p[k] for k in ('pl', 'pm', 'wa', 'wb', 'pc', 'pcM')]
    scale, xc, yc = fit_for(ids, None, span_w=size*ICON_SPAN)
    cx = size/2*ss - (xc-AX_X)*scale*ss
    cy = size/2*ss + (AX_Y - yc)*scale*ss
    halo_w = STROKE_ICON + 2*HALO_ICON
    def m(raw):
        return [(cx + (q[0]-AX_X)*scale*ss, cy + (q[1]-AX_Y)*scale*ss) for q in as_pts(raw, 60)]
    lw = max(1, round(STROKE_ICON * scale * ss))
    stand = Image.new('RGBA', (S, S), (0, 0, 0, 0))
    sd = ImageDraw.Draw(stand)
    for k in ('pl', 'pm', 'wa', 'wb'):
        stroke_icon_pts(sd, m(p[k]), ICON_STAND, lw)
    # the pages' air, erased from the stand, so the book sits in the stand
    erase = Image.new('L', (S, S), 0)
    ed = ImageDraw.Draw(erase)
    for k in ('pc', 'pcM'):
        pts = m(p[k])
        ed.polygon(pts, fill=255)
        ed.line(pts + [pts[0]], fill=255, width=max(1, round(halo_w*scale*ss)), joint='curve')
    stand.paste((0, 0, 0, 0), (0, 0), erase)
    out_im = Image.new('RGBA', (S, S), (0, 0, 0, 0))
    out_im.alpha_composite(stand)
    od = ImageDraw.Draw(out_im)
    for k in ('ca', 'cb'):
        stroke_icon_pts(od, m(p[k]), ICON_STAND, lw)
    for k in ('pc', 'pcM'):
        od.polygon(m(p[k]), fill=ICON_LINE)
        stroke_icon_pts(od, m(p[k]), ICON_LINE, lw)
    # crop to the ink, with a stroke's air, so the height the graphic asks for
    # is the drawing's own and not the canvas's
    x0t, y0t, x1t, y1t = trace_bbox(ids)
    pad = STROKE_ICON / 2 + 0.5
    x0 = (cx + (x0t - AX_X - pad)*scale*ss)
    x1 = (cx + (x1t - AX_X + pad)*scale*ss)
    y0 = (cy + (y0t - AX_Y - pad)*scale*ss)
    y1 = (cy + (y1t - AX_Y + pad)*scale*ss)
    crop = out_im.crop((int(x0), int(y0), int(x1), int(y1)))
    out_im = crop.resize((max(1, round(crop.width * size / crop.height)), size), Image.LANCZOS)
    if out:
        out_im.save(out)
    return out_im

DENS = [('mdpi', 48, 48), ('hdpi', 72, 72), ('xhdpi', 96, 96),
        ('xxhdpi', 144, 144), ('xxxhdpi', 192, 192)]

# The optical ladder. Even at 3.2, a legacy tile at 48 is under a pixel, so the
# two smallest tiles take more weight and more air; 96 and up are the base
# weight, and the geometry never moves. The launcher's vector and the store icon
# keep one weight because the vector is rasterized at 72 dp and up and cannot
# change weight per density (owner decision, 11.6: the any-size session).
OPTICAL = {48: (4.6, 2.3), 72: (3.8, 1.9)}


def optical(size):
    return OPTICAL.get(size, (STROKE_ICON, HALO_ICON))


def legacy_png(size, out=None):
    im = raster_canvas(size, 4)
    p = fg_pieces()
    ids = [p[k] for k in ('pl', 'pm', 'wa', 'wb', 'pc', 'pcM')]
    scale, xc, yc = fit_for(ids, None, span_w=size*ICON_SPAN)
    paper_bg(im, ICON_FIELD)
    stroke, halo = optical(size)
    draw_fg(im, scale, size/2*4 - (xc-AX_X)*scale*4, size/2*4 + (AX_Y-yc)*scale*4, 4,
            stroke=stroke, halo=halo, stand=ICON_STAND, line=ICON_LINE, field=ICON_FIELD)
    result = im.convert('RGB').resize((size, size), Image.LANCZOS)
    if out:
        result.save(out)
    return result

def share_png(size, out=None):
    im = raster_canvas(size, 4)
    p = fg_pieces()
    ids = [p[k] for k in ('pl', 'pm', 'wa', 'wb', 'pc', 'pcM')]
    scale, xc, yc = fit_for(ids, None, span_w=size*0.855)
    dr = ImageDraw.Draw(im)
    ink_w = 3.59*scale      # the mark's own stroke, in trace units
    halo_w = (3.59 + 2*5.1) * scale
    cx = size/2.0*4 - (xc-AX_X)*scale*4
    cy = size/2.0*4 + (AX_Y - yc)*scale*4
    lw = ink_w*4
    def m(raw):
        return [(cx + (q[0]-AX_X)*scale*4, cy + (q[1]-AX_Y)*scale*4) for q in as_pts(raw, 60)]
    for k in ('pl', 'pm', 'wa', 'wb', 'ca', 'cb'):
        stroke_pts(dr, m(p[k]), WHITE, max(2, round(halo_w*4)))
    for k in ('pc', 'pcM'):
        pts = m(p[k]); fill_pts(dr, pts, WHITE); stroke_pts(dr, pts, WHITE, max(2, round(halo_w*4)))
    for k in ('pl', 'pm', 'wa', 'wb', 'ca', 'cb'):
        stroke_pts(dr, m(p[k]), INK, max(1, round(lw)))
    for k in ('pc', 'pcM'):
        pts = m(p[k]); fill_pts(dr, pts, PAPER); stroke_pts(dr, pts, INK, max(1, round(lw)))
    im2 = im.resize((size, size), Image.LANCZOS)
    if out:
        im2.save(out)
    return im2

def book_mark_png(size, out=None):
    im = raster_canvas(size, 4)
    scale, xc, yc = fit_for(book_mark_ids(), None, span_w=size*0.916)
    draw_mono(im, scale, size/2*4 - (xc-AX_X)*scale*4, size/2*4, yc, 4, WHITE)
    im2 = im.resize((size, size), Image.LANCZOS)
    if out:
        im2.save(out)
    return im2

def book_mark_ids():
    return [plank(), mir_segs(plank()), wedge_arc(), mir_segs(wedge_arc()), book_silhouette()]

# The feature graphic lives in :tools, not here. This file drew it as a crop
# of the ten inch capture, and a crop of a capture is a liability: the box was
# measured against the 22.6 frame, so the 23.0 recapture left the drawing
# cutting a different verse and slicing its English at the canvas edge, and
# the verse it held is fifty words, which at the width Play gives the graphic
# is a gray field and not a sentence. The store's face is drawn from the
# content database now, by `./gradlew :tools:run --args=graphic`, and tested
# against Play's own cutoff band by :tools:test (owner decision, 24.3).
#
# What stays here is the mark: the drawing every icon surface carries, and
# the store icon and its crops, which the graphic recolors from.
STORE_ICON = os.path.join(ROOT, 'play-store/icon-512.png')

# ------------------------------------------------------------------- preview
def preview():
    """Render every surface family into TEMP. Nothing lands in the repo."""
    out = os.environ.get('TEMP', r'C:/Users/zn/AppData/Local/Temp')
    def W(name):
        return os.path.join(out, name)

    # The mark on the cover, with an optional reference sheet beside it.
    panels = []
    overlays = os.environ.get('QURAN_MARK_REFERENCE')
    if overlays and os.path.exists(overlays):
        ref = Image.open(overlays).convert('RGB')
        ref = ref.crop((0, 0, min(ref.width, ref.height), min(ref.width, ref.height)))
        panels.append(ref.resize((512, 512), Image.LANCZOS))
    panels.append(render_store(512).convert('RGB'))
    sheet = Image.new('RGB', (512*len(panels) + 16*(len(panels)+1), 536), (230, 230, 235))
    x = 16
    for panel in panels:
        sheet.paste(panel, (x, 12))
        x += 512 + 16
    sheet.save(W('mark_preview.png'))

    # Store icon at its practical sizes. The labels sit below each tile and
    # the canvas is computed from the tiles, so no last tile is clipped.
    sizes = (192, 96, 64, 48, 32, 24, 16)
    column = 210
    gap = 8
    margin = 16
    width = margin * 2 + column * len(sizes) + gap * (len(sizes) - 1)
    small = Image.new('RGB', (width, 250), (229, 230, 232))
    sd = ImageDraw.Draw(small)
    x = margin
    for size in sizes:
        tile = render_store(size).convert('RGB')
        small.paste(tile, (x + (column - size) // 2, 28))
        sd.text((x + 4, 226), str(size) + ' px', fill=(30, 30, 30))
        x += column + gap
    small.save(W('mark_small.png'))

    zoom_sizes = (48, 32, 24, 16)
    zoom = Image.new('RGB', (4 * 152 + 20, 206), (229, 230, 232))
    zd = ImageDraw.Draw(zoom)
    x = 10
    for size in zoom_sizes:
        tile = render_store(size).convert('RGB').resize((128, 128), Image.NEAREST)
        zoom.paste(tile, (x, 24))
        zd.text((x + 20, 166), str(size) + ' px, 8x', fill=(30, 30, 30))
        x += 152
    zoom.save(W('mark_small_zoom.png'))

    # The actual legacy tiles at their five densities.
    legacy = Image.new('RGB', (5 * 224 + 20, 250), (229, 230, 232))
    ld = ImageDraw.Draw(legacy)
    x = 10
    for name, size, _ in DENS:
        tile = legacy_png(size).convert('RGB')
        legacy.paste(tile, (x + (208 - size) // 2, 24))
        ld.text((x + 12, 224), name + ' ' + str(size), fill=(30, 30, 30))
        x += 224
    legacy.save(W('mark_legacy.png'))

    # The themed silhouette on the paper it is meant to read on.
    mono_sizes = (192, 96, 48, 32, 24)
    mono = Image.new('RGB', (260 + len(mono_sizes) * 200 + 20, 300), (229, 230, 232))
    md = ImageDraw.Draw(mono)
    ids = book_mark_ids()
    scale, xc, yc = fit_for(ids, None, span_w=224 * 0.8)
    mono_tile = raster_canvas(224, 8)
    paper_bg(mono_tile)
    draw_mono(mono_tile, scale, 112 * 8 - (xc - AX_X) * scale * 8,
              112 * 8, yc, 8, INK)
    mono.paste(mono_tile.convert('RGB').resize((224, 224), Image.LANCZOS), (10, 28))
    md.text((10, 258), '224 px', fill=(30, 30, 30))
    x = 260
    for size in mono_sizes:
        scale, xc, yc = fit_for(ids, None, span_w=size * 0.66)
        tile = raster_canvas(size, 8)
        paper_bg(tile)
        draw_mono(tile, scale, size/2*8 - (xc - AX_X) * scale * 8,
                  size/2*8, yc, 8, INK)
        tile = tile.convert('RGB').resize((size, size), Image.LANCZOS)
        mono.paste(tile, (x + (200 - size) // 2, 28 + (192 - size) // 2))
        md.text((x + 76, 258), str(size) + ' px', fill=(30, 30, 30))
        x += 200
    mono.save(W('mark_mono.png'))

    share_png(96, W('mark_share.png'))
    print('previews written:', out)

def emit():
    root = ROOT
    fg_note = ('The app\'s mark: an open book on its rehal, redrawn from the\n'
               '  owner\'s reference: the pages are sail arcs\n'
               '  diving into a spine that hangs a short tail; each plank folds\n'
               '  onto the page\'s edge, runs down beside the book, and its lower\n'
               '  end fans into a closed wedge foot whose air opens along the\n'
               '  plank so the gap between the leg and the closing arc reads at\n'
               '  the smallest tiles. One drawing runs on every icon surface, in\n'
               '  the cover\'s three tones: solid paper for the book, filled in its\n'
               '  own line (owner decision, 2.3); the night\'s gold for the stand,\n'
               '  which stays line art; and the ultramarine field the app acts in,\n'
               '  with the field\'s own strokes keeping air between the stand and\n'
               '  the book\'s edges. The 48 and 72 px legacy tiles take their own\n'
               '  optical weight for their size (owner decision, 1.2).')
    mono_note = ('The themed launcher layer: the same book on its stand as a solid\n'
                 '  silhouette, one band per plank, each lower end closed as a wedge,\n'
                 '  with a clean scaled copy of the book cut out of the bands so the shape\n'
                 '  reads at 24 dp without a stair-stepped margin.')
    open(os.path.join(root, 'app/src/main/res/drawable/ic_launcher_foreground.xml'), 'w', newline='\n').write(fg_xml(fg_note))
    open(os.path.join(root, 'app/src/main/res/drawable/ic_launcher_monochrome.xml'), 'w', newline='\n').write(mono_xml(mono_note))
    # The shortcut door: the launcher foreground is a 108 dp canvas with the
    # mark at 41.5 percent, which is right under a mask and too small in a 48 dp
    # shortcut tile. The door gets the same drawing at 86 percent of a 48 dp
    # canvas, so the mark stands at the tile's own size (owner report, 11.6: the
    # surfaces session).
    door = 48.0
    door_scale = 0.86 * door / 115.0
    door_stroke, door_halo = optical(48)
    open(os.path.join(root, 'app/src/main/res/drawable/ic_shortcut_mark.xml'), 'w',
         newline='\n').write(
        mark_xml('The shortcut door: the app\'s mark at 86 percent of a 48 dp canvas,\n'
                 '  one ink on the theme\'s paper, drawn from the same geometry as\n'
                 '  the launcher, the share mark, and the store icon. The door is a\n'
                 '  tile of its own and stands on light paper, so it keeps the ink\n'
                 '  the mark wore before the cover\'s palette (owner decision, 1.1).',
                 door, door_scale, door / 2, door / 2,
                 door_stroke * door_scale,
                 (door_stroke + 2 * door_halo) * door_scale,
                 line='@color/icon_ink', stand='@color/icon_ink', ground='@color/paper'))
    for name, size, _ in DENS:
        legacy_png(size, os.path.join(root, f'app/src/main/res/mipmap-{name}/ic_launcher.png'))
        share_png(size // 2, os.path.join(root, f'app/src/main/res/drawable-{name}/ic_share_mark.png'))
        book_mark_png(size // 2, os.path.join(root, f'ui-kit/src/main/res/drawable-{name}/ic_book_mark.png'))
    render_store(512, os.path.join(root, 'play-store/icon-512.png'))
    mark_png(512, os.path.join(root, 'play-store/mark.png'))
    print('emitted')

if __name__ == '__main__':
    if len(sys.argv) > 1 and sys.argv[1] == 'emit':
        emit()
    else:
        preview()
