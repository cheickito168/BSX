/* inject.c — injection ptrace puis détachement immédiat. */
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <unistd.h>
#include <dlfcn.h>
#include <sys/ptrace.h>
#include <sys/wait.h>
#include <sys/uio.h>
#include <elf.h>

struct uregs { unsigned long r[31]; unsigned long sp, pc, pstate; };

static int rdregs(int pid, struct uregs *g) {
    struct iovec i = { g, sizeof *g };
    return ptrace(PTRACE_GETREGSET, pid, (void *)NT_PRSTATUS, &i);
}
static int wrregs(int pid, struct uregs *g) {
    struct iovec i = { g, sizeof *g };
    return ptrace(PTRACE_SETREGSET, pid, (void *)NT_PRSTATUS, &i);
}
static int poke(int pid, unsigned long a, const void *b, size_t n) {
    for (size_t i = 0; i < n; i += 8) {
        unsigned long w = 0;
        size_t c = (n - i) < 8 ? (n - i) : 8;
        memcpy(&w, (const char *)b + i, c);
        if (ptrace(PTRACE_POKEDATA, pid, a + i, (void *)w) < 0) return -1;
    }
    return 0;
}
static unsigned long sym(const char *l, const char *n) {
    void *h = dlopen(l, RTLD_NOW);
    return h ? (unsigned long)dlsym(h, n) : 0;
}
static unsigned long rcall(int pid, struct uregs *s, unsigned long fn,
                           unsigned long a0, unsigned long a1) {
    struct uregs g = *s;
    g.r[0] = a0; g.r[1] = a1; g.r[30] = 0; g.pc = fn;
    if (wrregs(pid, &g) < 0) return 0;
    int st;
    ptrace(PTRACE_CONT, pid, 0, 0);
    waitpid(pid, &st, __WALL);
    if (!WIFSTOPPED(st)) return 0;
    struct uregs o;
    if (rdregs(pid, &o) < 0) return 0;
    return o.r[0];
}

int main(int argc, char **argv) {
    if (argc < 3) { fprintf(stderr, "usage: %s <pid> <lib.so>\n", argv[0]); return 1; }

    int pid = atoi(argv[1]);
    const char *lib = argv[2];

    if (ptrace(PTRACE_ATTACH, pid, 0, 0) < 0) { perror("attach"); return 1; }
    int st;
    waitpid(pid, &st, __WALL);

    struct uregs s;
    if (rdregs(pid, &s) < 0) { perror("getregs"); return 1; }

    unsigned long buf = (s.sp - 0x800) & ~0xFUL;
    if (poke(pid, buf, lib, strlen(lib) + 1) < 0) { perror("poke"); return 1; }

    unsigned long fn = sym("libdl.so", "__loader_dlopen");
    if (!fn) fn = sym("/system/bin/linker64", "__loader_dlopen");
    if (!fn) fn = sym("libdl.so", "dlopen");
    if (!fn) { fprintf(stderr, "dlopen introuvable\n"); return 1; }

    unsigned long h = rcall(pid, &s, fn, buf, RTLD_NOW | RTLD_GLOBAL);

    wrregs(pid, &s);
    ptrace(PTRACE_DETACH, pid, 0, 0);

    if (!h) { fprintf(stderr, "injection echouee\n"); return 2; }
    printf("OK %lx\n", h);
    return 0;
}
