/* payload.c — moteur de hook, résolution il2cpp, extraction, boucle. */
#include <stdio.h>
#include <string.h>
#include <stdint.h>
#include <unistd.h>
#include <fcntl.h>
#include <dlfcn.h>
#include <pthread.h>
#include <sys/mman.h>

#define CFG_PATH "/data/local/tmp/.bsx/cfg"
#define MAGIC    0x42535831u
#define MAXHOOK  16
#define MAXNET   32
#define MAXSNIFF 16
#define MAXVAL   8
#define ID_MIN   1000
#define ID_MAX   99999999

typedef struct {
    uint32_t magic;
    volatile int32_t armed;
    volatile int32_t skin_id;
    volatile int32_t net_armed;
    volatile int32_t net_ready;
    volatile int32_t status;
    volatile int32_t nfound;
    volatile int32_t nnet;
    volatile int32_t nval;
    volatile int32_t mode;
    volatile int32_t scan_step;
    volatile int32_t fails;
    volatile int32_t last_good;
    volatile int32_t auto_arm;
    char log[256];
    char last_seen[128];
    char skin_path[64];
} bsx_cfg_t;

static bsx_cfg_t *g_cfg;

/* ------------------------- moteur de hook ------------------------- */
typedef struct { void *t, *tr; int arg, live; uint8_t sav[16]; int nc; } hook_t;

#define PAGE 4096
static uint8_t *g_pool;
static size_t g_off;

static void *talloc(size_t n) {
    if (!g_pool)
        g_pool = mmap(NULL, PAGE * 8, PROT_READ | PROT_WRITE | PROT_EXEC,
                      MAP_PRIVATE | MAP_ANONYMOUS, -1, 0);
    if (g_pool == MAP_FAILED || g_off + n > PAGE * 8) return NULL;
    void *p = g_pool + g_off;
    g_off += (n + 15) & ~15UL;
    return p;
}
static int ilen(uint32_t i) {
    if ((i & 0x3B000000) == 0x18000000) return 8;
    if ((i & 0x3A000000) == 0x28000000) return 8;
    return 4;
}
static int reloc(uint32_t *in, uint64_t o, uint64_t n) {
    uint32_t i = *in;
    if ((i & 0xFC000000) == 0x14000000 || (i & 0xFC000000) == 0x94000000) {
        int64_t d = (int64_t)((i & 0x03FFFFFF) << 2);
        if (d & 0x08000000) d |= ~0x0FFFFFFFLL;
        int64_t k = (((int64_t)(o + d)) - (int64_t)n) >> 2;
        *in = (i & 0xFC000000) | (uint32_t)(k & 0x03FFFFFF);
        return 0;
    }
    if ((i & 0x1F000000) == 0x10000000) {
        int64_t m = (((i >> 5) & 0x7FFFF) << 2) | (i & 3);
        m = (m << 41) >> 41;
        uint64_t dst = (i & 0x80000000) ? ((o & ~0xFFFULL) + (m << 12)) : (o + m);
        int64_t k = (i & 0x80000000)
            ? (((int64_t)(dst & ~0xFFFULL) - (int64_t)(n & ~0xFFFULL)) >> 12)
            : ((int64_t)dst - (int64_t)n);
        *in = (i & 0x9F00001F) | (uint32_t)((k & 3) << 29) | (uint32_t)(((k >> 2) & 0x7FFFF) << 5);
        return 0;
    }
    if ((i & 0xFF000010) == 0x54000000) return -1;
    if ((i & 0x7E000000) == 0x34000000) return -1;
    if ((i & 0x7E000000) == 0x36000000) return -1;
    return 0;
}
static int hook_on(hook_t *h, void *tgt, void *rep) {
    h->t = tgt;
    h->nc = 0;
    size_t need = 0;
    while (need < 16) {
        int l = ilen(*(uint32_t *)((uint8_t *)tgt + need));
        if (need + l > 16) return -1;
        memcpy(h->sav + need, (uint8_t *)tgt + need, l);
        need += l;
    }
    uint8_t *t = talloc(need + 16);
    if (!t) return -1;
    size_t o = 0;
    while (o < need) {
        uint32_t i;
        memcpy(&i, h->sav + o, 4);
        if (reloc(&i, (uint64_t)tgt + o, (uint64_t)t + o) < 0) return -1;
        memcpy(t + o, &i, ilen(i));
        o += ilen(i);
    }
    uint64_t back = (uint64_t)tgt + need;
    memcpy(t + o, "\x50\x00\x00\x58\x00\x02\x1F\xD6", 8);
    memcpy(t + o + 8, &back, 8);
    __builtin___clear_cache((char *)t, (char *)t + o + 16);
    h->tr = t;
    h->nc = need;

    uintptr_t pg = (uintptr_t)tgt & ~(PAGE - 1);
    mprotect((void *)pg, PAGE * 2, PROT_READ | PROT_WRITE | PROT_EXEC);
    uint8_t s[16];
    memcpy(s, "\x50\x00\x00\x58\x00\x02\x1F\xD6", 8);
    uint64_t d = (uint64_t)rep;
    memcpy(s + 8, &d, 8);
    memcpy((void *)tgt, s, 16);
    __builtin___clear_cache((char *)tgt, (char *)tgt + 16);
    h->live = 1;
    return 0;
}
static void hook_off(hook_t *h) {
    if (!h->t || !h->nc) return;
    uintptr_t pg = (uintptr_t)h->t & ~(PAGE - 1);
    mprotect((void *)pg, PAGE * 2, PROT_READ | PROT_WRITE | PROT_EXEC);
    memcpy(h->t, h->sav, h->nc);
    __builtin___clear_cache((char *)h->t, (char *)h->t + h->nc);
    h->t = NULL;
    h->nc = 0;
    h->live = 0;
}

/* ------------------------- il2cpp ------------------------- */
typedef void *(*f_v)(void);
typedef void *(*f_a)(void *, size_t *);
typedef const char *(*f_c)(void *);
typedef size_t (*f_z)(void *);
typedef void *(*f_i)(void *, size_t);
typedef void *(*f_f)(void *, void **);
typedef uint32_t (*f_u)(void *);
typedef void *(*f_p)(void *, uint32_t);
typedef void *(*f_pp)(void *);
typedef void *(*f_pc)(void *, const char *);
typedef uint32_t (*f_pu)(void *);
typedef int (*f_pi)(void *);
typedef size_t (*f_o)(void *);
typedef void (*f_sg)(void *, void *);

static f_v A_dg;
static f_a A_dga, A_agi;
static f_c A_ign, A_cgn, A_cgns, A_mgn;
static f_z A_icc;
static f_i A_igc;
static f_f A_cgm, A_cgf;
static f_u A_mpc;
static f_p A_mgp;
static f_pp A_fgt, A_ecl, A_cft;
static f_pc A_cgfbn;
static f_pu A_cis;
static f_pi A_fgf, A_civ;
static f_o A_fgo;
static f_sg A_fsg;

#define T_I4 8
#define T_U4 9
#define T_SZARR 0x1D
#define T_ARR 0x14
#define T_CLASS 0x12
#define T_GEN 0x15
#define F_STATIC 0x10

static int il2cpp_up(void) {
    void *h = dlopen("libil2cpp.so", RTLD_NOW | RTLD_NOLOAD);
    if (!h) return -1;
#define G(v, n) v = (void *)dlsym(h, n); if (!v) return -1
    G(A_dg, "il2cpp_domain_get");
    G(A_dga, "il2cpp_domain_get_assemblies");
    G(A_agi, "il2cpp_assembly_get_image");
    G(A_ign, "il2cpp_image_get_name");
    G(A_icc, "il2cpp_image_get_class_count");
    G(A_igc, "il2cpp_image_get_class");
    G(A_cgn, "il2cpp_class_get_name");
    G(A_cgns, "il2cpp_class_get_namespace");
    G(A_cgm, "il2cpp_class_get_methods");
    G(A_mgn, "il2cpp_method_get_name");
    G(A_mpc, "il2cpp_method_get_param_count");
    G(A_mgp, "il2cpp_method_get_param");
    G(A_cgf, "il2cpp_class_get_fields");
    G(A_fgf, "il2cpp_field_get_flags");
    G(A_fgo, "il2cpp_field_get_offset");
    G(A_fgt, "il2cpp_field_get_type");
    G(A_fsg, "il2cpp_field_static_get_value");
    G(A_ecl, "il2cpp_class_get_element_class");
    G(A_cgfbn, "il2cpp_class_get_field_from_name");
    G(A_cft, "il2cpp_class_from_type");
    G(A_cis, "il2cpp_class_instance_size");
    G(A_civ, "il2cpp_class_is_valuetype");
#undef G
    return 0;
}
static int ftype(void *f) {
    void *t = A_fgt(f);
    return t ? *(uint8_t *)((uint8_t *)t + 10) : 0;
}

/* ------------------------- thunks ------------------------- */
typedef void (*fn8)(void *, void *, void *, void *, void *, void *, void *, void *);
typedef long (*fn8r)(void *, void *, void *, void *, void *, void *, void *, void *);

static hook_t g_hk[MAXHOOK], g_net[MAXNET], g_sn[MAXSNIFF], g_vl[MAXVAL];
static int32_t g_seen[64];
static int g_seen_n;

static void remember(int32_t v) {
    if (v < ID_MIN || v > ID_MAX) return;
    for (int i = 0; i < g_seen_n; i++) if (g_seen[i] == v) return;
    if (g_seen_n < 64) g_seen[g_seen_n++] = v;
    snprintf(g_cfg->last_seen, 128, "%d", v);
}
static void emit(int32_t v) {
    const char *p = g_cfg->skin_path[0] ? g_cfg->skin_path : "/data/local/tmp/.bsx/skins.txt";
    int fd = open(p, O_WRONLY | O_CREAT | O_APPEND, 0666);
    if (fd < 0) return;
    char b[24];
    int n = snprintf(b, sizeof b, "%d\n", v);
    write(fd, b, n);
    close(fd);
}
static int32_t rw(int32_t v) {
    if (!g_cfg->armed || !g_cfg->net_armed || !g_cfg->net_ready) return v;
    for (int i = 0; i < g_seen_n; i++) if (g_seen[i] == v) return g_cfg->skin_id;
    return v;
}

#define ARGS8 void*a,void*b,void*c,void*d,void*e,void*f,void*g,void*h
#define PASS8 a,b,c,d,e,f,g,h

#define SB(S,I) { void* v[8]={a,b,c,d,e,f,g,h}; \
    if (g_hk[S].live && g_cfg->armed) v[I]=(void*)(intptr_t)g_cfg->skin_id; \
    ((fn8)g_hk[S].tr)(v[0],v[1],v[2],v[3],v[4],v[5],v[6],v[7]); }
#define SD(S) \
  static void s##S##_0(ARGS8) SB(S,0) static void s##S##_1(ARGS8) SB(S,1) \
  static void s##S##_2(ARGS8) SB(S,2) static void s##S##_3(ARGS8) SB(S,3) \
  static void s##S##_4(ARGS8) SB(S,4) static void s##S##_5(ARGS8) SB(S,5) \
  static void s##S##_6(ARGS8) SB(S,6) static void s##S##_7(ARGS8) SB(S,7)
SD(0) SD(1) SD(2) SD(3) SD(4) SD(5) SD(6) SD(7)

#define NB(S,I) { void* v[8]={a,b,c,d,e,f,g,h}; \
    v[I]=(void*)(intptr_t)rw((int32_t)(intptr_t)v[I]); \
    ((fn8)g_net[S].tr)(v[0],v[1],v[2],v[3],v[4],v[5],v[6],v[7]); }
#define ND(S) \
  static void n##S##_0(ARGS8) NB(S,0) static void n##S##_1(ARGS8) NB(S,1) \
  static void n##S##_2(ARGS8) NB(S,2) static void n##S##_3(ARGS8) NB(S,3) \
  static void n##S##_4(ARGS8) NB(S,4) static void n##S##_5(ARGS8) NB(S,5) \
  static void n##S##_6(ARGS8) NB(S,6) static void n##S##_7(ARGS8) NB(S,7)
ND(0) ND(1) ND(2) ND(3)

#define QB(S) { long r=((fn8r)g_sn[S].tr)(PASS8); \
    if (r >= ID_MIN && r <= ID_MAX) { remember((int32_t)r); emit((int32_t)r); } return r; }
#define QD(S) static long q##S(ARGS8) QB(S)
QD(0) QD(1) QD(2) QD(3)

#define VB(S) { long r=((fn8r)g_vl[S].tr)(PASS8); int32_t id=(int32_t)(intptr_t)a; \
    if (g_cfg->armed && id == g_cfg->skin_id) { \
        if (!r) { if (++g_cfg->fails >= 3) { g_cfg->status = 4; \
                     if (g_cfg->last_good > 0) g_cfg->skin_id = g_cfg->last_good; \
                     g_cfg->fails = 0; } } \
        else { g_cfg->fails = 0; g_cfg->last_good = id; g_cfg->status = 1; } } return r; }
#define VD(S) static long v##S(ARGS8) VB(S)
VD(0) VD(1) VD(2) VD(3)

#define TAB8(P) { \
  {(void*)P##0_0,(void*)P##0_1,(void*)P##0_2,(void*)P##0_3,(void*)P##0_4,(void*)P##0_5,(void*)P##0_6,(void*)P##0_7}, \
  {(void*)P##1_0,(void*)P##1_1,(void*)P##1_2,(void*)P##1_3,(void*)P##1_4,(void*)P##1_5,(void*)P##1_6,(void*)P##1_7}, \
  {(void*)P##2_0,(void*)P##2_1,(void*)P##2_2,(void*)P##2_3,(void*)P##2_4,(void*)P##2_5,(void*)P##2_6,(void*)P##2_7}, \
  {(void*)P##3_0,(void*)P##3_1,(void*)P##3_2,(void*)P##3_3,(void*)P##3_4,(void*)P##3_5,(void*)P##3_6,(void*)P##3_7} }

static void *const g_srep[8][8] = TAB8(s);
static void *const g_nrep[4][8] = TAB8(n);
static void *const g_qrep[4] = { (void *)q0, (void *)q1, (void *)q2, (void *)q3 };
static void *const g_vrep[4] = { (void *)v0, (void *)v1, (void *)v2, (void *)v3 };

/* ------------------------- sélection ------------------------- */
static int int_arg(void *mi, uint32_t n, int *a) {
    for (uint32_t i = 0; i < n && i < 8; i++) {
        void *t = A_mgp(mi, i);
        if (!t) continue;
        uint8_t k = *(uint8_t *)((uint8_t *)t + 10);
        if (k == T_I4 || k == T_U4) { *a = (int)i; return 1; }
    }
    return 0;
}
static int is_set(const char *c, const char *m) {
    if (!c || !m || (!strstr(c, "Skin") && !strstr(c, "skin"))) return 0;
    return strstr(m, "Set") || strstr(m, "Apply") || strstr(m, "Equip");
}
static int is_wr(const char *c, const char *m) {
    if (!c || !m || (!strstr(m, "Write") && !strstr(m, "Put") && !strstr(m, "Encode"))) return 0;
    return strstr(c, "Writer") || strstr(c, "Stream") || strstr(c, "Buffer") ||
           strstr(c, "Packet") || strstr(c, "Serializer") || strstr(c, "Net");
}
static int is_sn(const char *c, const char *m) {
    if (!c || !m || !strstr(c, "Skin")) return 0;
    return strstr(m, "Get") || strstr(m, "Find") || strstr(m, "ById");
}
static int is_vl(const char *c, const char *m) {
    if (!c || !m || !strstr(c, "Skin")) return 0;
    return strstr(m, "Get") || strstr(m, "Find");
}

static void scan(int mode) {
    size_t n = 0;
    void *as = A_dga(A_dg(), &n);
    int ls = 0, ln = 0, lq = 0, lv = 0;

    for (size_t i = 0; i < n; i++) {
        void *img = A_agi(((void **)as)[i]);
        if (!img) continue;
        size_t cc = A_icc(img);
        for (size_t j = 0; j < cc; j++) {
            void *k = A_igc(img, j);
            if (!k) continue;
            const char *c = A_cgn(k);
            void *it = NULL, *mi;
            while ((mi = A_cgm(k, &it))) {
                const char *m = A_mgn(mi);
                void *p = *(void **)mi;
                if (!p) continue;
                int a = -1;
                uint32_t np = A_mpc(mi);

                if (mode == 0 && ls < MAXHOOK && is_set(c, m) && int_arg(mi, np, &a)) {
                    g_hk[ls].arg = a;
                    if (hook_on(&g_hk[ls], p, g_srep[ls][a]) == 0) {
                        snprintf(g_cfg->log, 256, "SET %s.%s(%d)", c, m, a);
                        ls++;
                    }
                } else if (mode == 1 && ln < MAXNET && is_wr(c, m) && int_arg(mi, np, &a)) {
                    g_net[ln].arg = a;
                    if (hook_on(&g_net[ln], p, g_nrep[ln][a]) == 0) {
                        snprintf(g_cfg->log, 256, "NET %s.%s(%d)", c, m, a);
                        ln++;
                    }
                } else if (mode == 2 && lq < MAXSNIFF && is_sn(c, m) && np == 0) {
                    if (hook_on(&g_sn[lq], p, g_qrep[lq]) == 0) lq++;
                } else if (mode == 2 && lv < MAXVAL && is_vl(c, m) && np == 1 &&
                           int_arg(mi, np, &a) && a == 0) {
                    if (hook_on(&g_vl[lv], p, g_vrep[lv]) == 0) lv++;
                }
            }
        }
    }
    if (mode == 0) g_cfg->nfound = ls;
    if (mode == 1) g_cfg->nnet = ln;
    if (mode == 2) {
        g_cfg->nval = lv;
        snprintf(g_cfg->log, 256, "sniff %d getters / %d validateurs", lq, lv);
    }
}

/* ------------------------- extraction ------------------------- */
static int ok_id(int32_t v) { return v >= ID_MIN && v <= ID_MAX; }

static void sweep(void *base, int32_t stride) {
    for (int32_t o = 0; o + 4 <= stride; o += 4) {
        int32_t v = *(int32_t *)((uint8_t *)base + o);
        if (ok_id(v)) emit(v);
    }
}
static void coll(void *inst, void *klass) {
    static const char *nm[] = { "_items", "_entries", "_array", "items", "entries" };
    for (int x = 0; x < 5; x++) {
        void *f = A_cgfbn(klass, nm[x]);
        if (!f) continue;
        int t = ftype(f);
        if (t != T_SZARR && t != T_ARR) continue;

        void *arr = *(void **)((uint8_t *)inst + A_fgo(f));
        if (!arr) continue;
        int32_t len = *(int32_t *)((uint8_t *)arr + 24);
        if (len <= 0 || len > 50000) continue;

        void *ec = A_cft(A_fgt(f));
        int32_t st = ec ? (int32_t)A_cis(ec) : 8;
        if (st <= 0 || st > 512) st = 8;
        int val = ec && A_civ(ec);

        for (int32_t i = 0; i < len; i++) {
            if (val) sweep((uint8_t *)arr + 32 + i * st, st);
            else {
                void *e = *(void **)((uint8_t *)arr + 32 + i * 8);
                if (e) sweep(e, st);
            }
        }
    }
}
static void fields_of(void *klass, void *inst) {
    void *it = NULL, *f;
    while ((f = A_cgf(klass, &it))) {
        int t = ftype(f);
        if (t == T_I4 || t == T_U4) {
            int32_t v = *(int32_t *)((uint8_t *)inst + A_fgo(f));
            if (ok_id(v)) emit(v);
        }
    }
}
static void dump_class(void *klass) {
    void *it = NULL, *f;
    while ((f = A_cgf(klass, &it))) {
        if (!(A_fgf(f) & F_STATIC)) continue;
        int t = ftype(f);

        if (t == T_I4 || t == T_U4) {
            int32_t v = 0;
            A_fsg(f, &v);
            if (ok_id(v)) emit(v);
        } else if (t == T_SZARR || t == T_ARR) {
            void *arr = NULL;
            A_fsg(f, &arr);
            if (!arr) continue;
            int32_t len = *(int32_t *)((uint8_t *)arr + 24);
            void *ec = A_ecl(klass);
            if (!ec || len <= 0 || len > 20000) continue;
            for (int32_t i = 0; i < len; i++) {
                void *e = *(void **)((uint8_t *)arr + 32 + i * 8);
                if (e) fields_of(ec, e);
            }
        } else if (t == T_CLASS || t == T_GEN) {
            void *c2 = A_cft(A_fgt(f));
            if (!c2) continue;
            void *inst = NULL;
            A_fsg(f, &inst);
            if (!inst) continue;
            coll(inst, c2);
            fields_of(c2, inst);
        }
    }
}
static void do_dump(void) {
    size_t n = 0;
    void *as = A_dga(A_dg(), &n);
    int cs = 0;
    for (size_t i = 0; i < n; i++) {
        void *img = A_agi(((void **)as)[i]);
        if (!img) continue;
        size_t cc = A_icc(img);
        for (size_t j = 0; j < cc; j++) {
            void *k = A_igc(img, j);
            if (!k) continue;
            const char *c = A_cgn(k);
            if (!c || (!strstr(c, "Skin") && !strstr(c, "skin"))) continue;
            dump_class(k);
            cs++;
        }
    }
    snprintf(g_cfg->log, 256, "dump %d classes", cs);
}

/* ------------------------- boucle ------------------------- */
static void *worker(void *_) {
    for (int i = 0; i < 900; i++) {
        FILE *f = fopen("/proc/self/maps", "r");
        if (f) {
            char l[512];
            int ok = 0;
            while (fgets(l, sizeof l, f))
                if (strstr(l, "libil2cpp.so")) { ok = 1; break; }
            fclose(f);
            if (ok) break;
        }
        usleep(100000);
    }
    usleep(600000);

    if (il2cpp_up() < 0) {
        g_cfg->status = 2;
        snprintf(g_cfg->log, 256, "il2cpp absent");
        return NULL;
    }

    g_cfg->status = 3;
    scan(0);
    if (g_cfg->nfound <= 0) {
        g_cfg->status = 2;
        snprintf(g_cfg->log, 256, "aucun setter");
        return NULL;
    }
    g_cfg->status = 1;
    scan(2);

    if (g_cfg->auto_arm && g_cfg->skin_id > 0) {
        usleep(1200000);
        g_cfg->armed = 1;
    }

    int ticks = 0;
    for (;;) {
        if (g_cfg->mode == 2) { do_dump(); g_cfg->mode = 0; }
        else if (g_cfg->mode == 1) { scan(2); g_cfg->mode = 0; }
        else if (g_cfg->mode == 3 && g_cfg->armed) {
            int32_t v = g_cfg->skin_id + (g_cfg->scan_step ? g_cfg->scan_step : 1);
            if (v > ID_MAX) v = ID_MIN;
            if (v < ID_MIN) v = ID_MAX;
            g_cfg->skin_id = v;
            snprintf(g_cfg->last_seen, 128, "%d", v);
        }
        if (g_cfg->net_armed && g_cfg->nnet == 0) scan(1);
        if (!g_cfg->net_ready && g_cfg->armed && ++ticks > 8) g_cfg->net_ready = 1;
        usleep(400000);
    }
    return NULL;
}

__attribute__((constructor))
static void boot(void) {
    int fd = open(CFG_PATH, O_RDWR);
    if (fd < 0) return;
    g_cfg = mmap(NULL, PAGE, PROT_READ | PROT_WRITE, MAP_SHARED, fd, 0);
    close(fd);
    if (g_cfg == MAP_FAILED || g_cfg->magic != MAGIC) return;
    pthread_t t;
    pthread_create(&t, NULL, worker, NULL);
    pthread_detach(t);
}