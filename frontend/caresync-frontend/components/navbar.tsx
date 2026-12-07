"use client";
import Link from "next/link";
import { useState } from "react";
import { Menu, X, ArrowUpRight } from "lucide-react";
import { Logo } from "@/components/logo";

const links = [{ label: "Home", href: "#home" }, { label: "About", href: "#about" }, { label: "Services", href: "#services" }, { label: "Features", href: "#features" }, { label: "Contact", href: "#contact" }];
export function Navbar() {
  const [open, setOpen] = useState(false);
  return <header className="glass-nav sticky top-0 z-50 border-b border-blue-100/70">
    <div className="container-shell flex h-[76px] items-center justify-between">
      <Link href="/"><Logo /></Link>
      <nav className="hidden items-center gap-8 md:flex">{links.map(l => <a key={l.label} href={l.href} className="text-sm font-semibold text-slate-600 transition hover:text-care-blue">{l.label}</a>)}</nav>
      <Link href="/login" className="hidden items-center gap-2 rounded-xl bg-care-blue px-5 py-3 text-sm font-bold text-white shadow-lg shadow-blue-700/20 transition hover:-translate-y-0.5 hover:bg-blue-700 md:flex">Login <ArrowUpRight size={16}/></Link>
      <button aria-label="Toggle navigation" onClick={() => setOpen(!open)} className="rounded-lg p-2 text-care-navy md:hidden">{open ? <X/> : <Menu/>}</button>
    </div>
    {open && <nav className="grid gap-1 border-t border-blue-100 bg-white px-6 py-4 md:hidden">{links.map(l => <a onClick={() => setOpen(false)} key={l.label} href={l.href} className="rounded-lg px-3 py-3 font-semibold text-slate-600 hover:bg-care-bg">{l.label}</a>)}<Link href="/login" className="mt-2 rounded-xl bg-care-blue px-4 py-3 text-center font-bold text-white">Login</Link></nav>}
  </header>;
}
