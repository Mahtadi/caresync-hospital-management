"use client";
import Link from "next/link";
import { FormEvent, useState } from "react";
import { Activity, ArrowLeft, Eye, EyeOff, LockKeyhole, Mail, ShieldCheck, UserRound, Phone } from "lucide-react";
import { Logo } from "@/components/logo";
import { useAuth } from "@/components/auth-provider";
import { useRouter } from "next/navigation";

export default function LoginPage() {
  const [mode, setMode] = useState<"login" | "register">("login");
  const [name,setName]=useState(""); const [phone,setPhone]=useState("");
  const [email,setEmail]=useState(""); const [password,setPassword]=useState("");
  const [rememberMe,setRememberMe]=useState(true); const [show,setShow]=useState(false);
  const [busy,setBusy]=useState(false); const [error,setError]=useState("");
  const {login,register}=useAuth(); const router=useRouter();
  async function submit(e:FormEvent<HTMLFormElement>) {
    e.preventDefault(); setError(""); setBusy(true);
    try {
      const user = mode === "login"
        ? await login({email,password,rememberMe})
        : await register({fullName:name,email,password,phone:phone || undefined});
      router.replace(user.role==="ADMIN"?"/dashboard/admin":user.role==="DOCTOR"?"/dashboard/doctor":"/dashboard/patient");
    } catch(err) { setError(err instanceof Error?err.message:"Unable to continue. Check your details and try again."); }
    finally { setBusy(false); }
  }
  return <main className="min-h-screen bg-care-bg p-4 sm:p-8">
    <div className="mx-auto grid min-h-[min(780px,calc(100vh-64px))] max-w-6xl overflow-hidden rounded-[32px] bg-white shadow-2xl shadow-blue-950/10 lg:grid-cols-[.92fr_1.08fr]">
      <aside className="photo-placeholder relative hidden flex-col justify-between overflow-hidden p-10 text-white lg:flex">
        <div className="absolute inset-0 bg-gradient-to-br from-care-navy/90 via-care-blue/75 to-care-cyan/50"/>
        <div className="relative"><Logo light/></div>
        <div className="relative max-w-sm"><div className="mb-5 grid h-16 w-16 place-items-center rounded-2xl border border-white/20 bg-white/10 backdrop-blur"><Activity size={34}/></div><p className="text-sm font-bold uppercase tracking-[.2em] text-cyan-100">Hospital Management System</p><h1 className="mt-4 text-5xl font-extrabold tracking-tight">CareSync</h1><p className="mt-4 text-lg text-blue-50">Better Care. Together.</p></div>
        <div className="relative"><svg className="h-12 w-full" viewBox="0 0 500 50" fill="none"><path d="M0 26H160L178 26L195 8L214 44L235 3L255 26H500" stroke="white" strokeWidth="2" opacity=".8"/></svg><p className="mt-3 text-xs text-blue-100/75">Connected care starts here.</p></div>
      </aside>
      <section className="flex items-center justify-center px-6 py-12 sm:px-12 lg:px-16">
        <div className="w-full max-w-md">
          <Link href="/" className="mb-10 inline-flex items-center gap-2 text-sm font-semibold text-slate-500 hover:text-care-blue"><ArrowLeft size={16}/> Back to home</Link>
          <div className="mb-8 lg:hidden"><Logo/></div>
          <p className="text-sm font-bold uppercase tracking-[.18em] text-care-blue">{mode === "login" ? "Welcome back" : "Patient registration"}</p>
          <h2 className="mt-2 text-3xl font-extrabold tracking-tight text-care-navy">{mode === "login" ? "Sign in to your account" : "Create your patient account"}</h2>
          <p className="mt-3 text-sm leading-6 text-slate-500">{mode === "login" ? "Enter your registered credentials to access your CareSync workspace." : "Register as a patient to browse doctors and request appointments. Doctor and admin accounts are created by the hospital administrator."}</p>
          <form onSubmit={submit} className="mt-8 space-y-4">
            {mode === "register" && <>
              <label className="block"><span className="mb-2 block text-sm font-bold text-care-navy">Full name</span><span className="flex items-center rounded-xl border border-slate-200 bg-slate-50 px-4 focus-within:border-care-blue focus-within:bg-white"><UserRound size={18} className="text-slate-400"/><input required maxLength={120} value={name} onChange={e=>setName(e.target.value)} placeholder="Your full name" className="w-full bg-transparent px-3 py-4 text-sm outline-none"/></span></label>
              <label className="block"><span className="mb-2 block text-sm font-bold text-care-navy">Phone (optional)</span><span className="flex items-center rounded-xl border border-slate-200 bg-slate-50 px-4 focus-within:border-care-blue focus-within:bg-white"><Phone size={18} className="text-slate-400"/><input type="tel" maxLength={30} value={phone} onChange={e=>setPhone(e.target.value)} placeholder="Phone number" className="w-full bg-transparent px-3 py-4 text-sm outline-none"/></span></label>
            </>}
            <label className="block"><span className="mb-2 block text-sm font-bold text-care-navy">Email address</span><span className="flex items-center rounded-xl border border-slate-200 bg-slate-50 px-4 focus-within:border-care-blue focus-within:bg-white"><Mail size={18} className="text-slate-400"/><input required type="email" autoComplete="username" value={email} onChange={e=>setEmail(e.target.value)} placeholder="you@example.com" className="w-full bg-transparent px-3 py-4 text-sm outline-none"/></span></label>
            <label className="block"><span className="mb-2 block text-sm font-bold text-care-navy">Password</span><span className="flex items-center rounded-xl border border-slate-200 bg-slate-50 px-4 focus-within:border-care-blue focus-within:bg-white"><LockKeyhole size={18} className="text-slate-400"/><input required minLength={8} maxLength={100} type={show?"text":"password"} autoComplete={mode === "login" ? "current-password" : "new-password"} value={password} onChange={e=>setPassword(e.target.value)} placeholder={mode === "login" ? "Enter your password" : "At least 8 characters"} className="w-full bg-transparent px-3 py-4 text-sm outline-none"/><button type="button" aria-label={show?"Hide password":"Show password"} onClick={()=>setShow(!show)} className="text-slate-400 hover:text-care-blue">{show?<EyeOff size={18}/>:<Eye size={18}/>}</button></span></label>
            {mode === "login" && <label className="flex cursor-pointer items-center gap-2 text-sm text-slate-600"><input type="checkbox" checked={rememberMe} onChange={e=>setRememberMe(e.target.checked)} className="h-4 w-4 accent-care-blue"/>Remember me</label>}
            {error&&<div role="alert" className="rounded-xl border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-700">{error}</div>}
            <button disabled={busy} className="flex w-full items-center justify-center gap-2 rounded-xl bg-care-blue px-5 py-4 font-bold text-white shadow-lg shadow-blue-700/20 transition hover:bg-blue-700 disabled:cursor-not-allowed disabled:opacity-60">{busy?(mode === "login"?"Signing in...":"Creating account..."):(mode === "login"?"Login":"Create patient account")} <ShieldCheck size={18}/></button>
          </form>
          <div className="my-7 flex items-center gap-4"><div className="h-px flex-1 bg-slate-200"/><span className="text-xs font-semibold uppercase tracking-wider text-slate-400">Secure access</span><div className="h-px flex-1 bg-slate-200"/></div>
          <p className="text-center text-sm text-slate-500">{mode === "login" ? "Don't have a patient account?" : "Already registered?"} <button type="button" onClick={()=>{setMode(mode === "login"?"register":"login");setError("");}} className="font-bold text-care-blue hover:underline">{mode === "login"?"Sign up":"Sign in"}</button></p>
          <p className="mt-8 text-center text-xs leading-5 text-slate-400">Doctor and administrator accounts are provisioned by the hospital administrator.</p>
        </div>
      </section>
    </div>
  </main>;
}
