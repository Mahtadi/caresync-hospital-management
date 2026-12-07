import Link from "next/link";
import { Activity, ArrowRight, CalendarDays, ClipboardList, HeartPulse, ShieldCheck, Stethoscope, Users, CheckCircle2, Clock3, Database } from "lucide-react";
import { Navbar } from "@/components/navbar";
import { Logo } from "@/components/logo";

const features = [
  { icon: CalendarDays, title: "Easy Appointment", desc: "Book, track and manage appointments without the usual back-and-forth." },
  { icon: Users, title: "Patient Management", desc: "Keep patient information organized and accessible to authorized staff." },
  { icon: HeartPulse, title: "Modern Care", desc: "Support informed care decisions with connected clinical workflows." },
  { icon: ShieldCheck, title: "Secure & Reliable", desc: "Role-based access helps protect sensitive hospital information." }
];
export default function HomePage() {
  return <main className="overflow-hidden">
    <Navbar/>
    <section id="home" className="relative">
      <div className="photo-placeholder absolute inset-0"/>
      <div className="absolute inset-0 bg-gradient-to-r from-white via-white/95 to-white/35"/>
      <div className="container-shell relative grid min-h-[620px] items-center py-20 lg:grid-cols-[1.05fr_.95fr]">
        <div className="max-w-[620px]">
          <div className="mb-6 inline-flex items-center gap-2 rounded-full border border-blue-100 bg-white/80 px-4 py-2 text-xs font-bold uppercase tracking-[.15em] text-care-blue shadow-sm"><span className="h-2 w-2 rounded-full bg-care-cyan"/> Healthcare, connected</div>
          <h1 className="text-5xl font-extrabold leading-[1.08] tracking-tight text-care-navy sm:text-6xl lg:text-[66px]">Smarter Healthcare.<br/><span className="text-care-blue">A Healthier Tomorrow.</span></h1>
          <p className="mt-7 max-w-[550px] text-lg leading-8 text-slate-600">CareSync Hospital Management System helps you manage patients, appointments and hospital operations efficiently and securely.</p>
          <div className="mt-9 flex flex-wrap gap-3"><Link href="/login" className="inline-flex items-center gap-3 rounded-xl bg-care-blue px-7 py-4 font-bold text-white shadow-xl shadow-blue-700/20 transition hover:-translate-y-1 hover:bg-blue-700">Get Started <ArrowRight size={18}/></Link><a href="#about" className="rounded-xl border border-blue-200 bg-white/80 px-7 py-4 font-bold text-care-navy transition hover:bg-white">Learn More</a></div>
          <div className="mt-12 flex flex-wrap gap-8 text-sm text-slate-600"><span className="flex items-center gap-2"><CheckCircle2 size={17} className="text-care-cyan"/> Connected workflows</span><span className="flex items-center gap-2"><ShieldCheck size={17} className="text-care-cyan"/> Secure access</span></div>
        </div>
        <div className="relative hidden h-[420px] lg:block">
          <div className="absolute right-2 top-8 h-[360px] w-[88%] rounded-[36px] border-[10px] border-white/70 bg-gradient-to-br from-blue-200/80 via-white/30 to-cyan-100/70 shadow-2xl shadow-blue-900/15"/>
          <div className="absolute -bottom-2 left-0 rounded-2xl border border-white bg-white/90 p-5 shadow-soft backdrop-blur"><div className="flex items-center gap-3"><div className="rounded-xl bg-blue-50 p-3 text-care-blue"><Clock3/></div><div><p className="text-xs font-semibold text-slate-500">Care coordination</p><p className="font-extrabold text-care-navy">Everything in sync</p></div></div></div>
          <div className="absolute right-0 top-16 rounded-2xl border border-white bg-white/90 p-5 shadow-soft"><div className="flex items-center gap-3"><div className="rounded-xl bg-cyan-50 p-3 text-care-cyan"><Activity/></div><div><p className="text-xs font-semibold text-slate-500">One connected platform</p><p className="font-extrabold text-care-navy">Better care delivery</p></div></div></div>
        </div>
      </div>
    </section>

    <section id="features" className="container-shell py-24">
      <div className="mx-auto mb-12 max-w-2xl text-center"><p className="text-xs font-extrabold uppercase tracking-[.2em] text-care-blue">Why CareSync</p><h2 className="mt-3 text-3xl font-extrabold tracking-tight text-care-navy sm:text-4xl">Everything your hospital needs, in sync.</h2><p className="mt-4 leading-7 text-slate-600">A clear, connected workspace for the people who make better healthcare possible.</p></div>
      <div className="grid gap-5 sm:grid-cols-2 lg:grid-cols-4">{features.map(({icon: Icon,title,desc})=><article key={title} className="rounded-3xl border border-blue-100/80 bg-white p-7 shadow-[0_8px_30px_rgba(16,43,80,.04)] transition hover:-translate-y-1 hover:shadow-soft"><div className="mb-6 grid h-14 w-14 place-items-center rounded-2xl bg-care-pale text-care-blue"><Icon size={26}/></div><h3 className="text-lg font-extrabold text-care-navy">{title}</h3><p className="mt-3 text-sm leading-6 text-slate-500">{desc}</p></article>)}</div>
    </section>

    <section id="about" className="bg-white py-24">
      <div className="container-shell grid items-center gap-14 lg:grid-cols-2">
        <div className="photo-placeholder relative min-h-[390px] overflow-hidden rounded-[32px] shadow-soft"><div className="absolute inset-5 rounded-[24px] border border-white/60"/><div className="absolute bottom-7 left-7 rounded-2xl bg-white/90 p-5 shadow-lg backdrop-blur"><div className="flex items-center gap-3"><div className="rounded-xl bg-blue-50 p-3 text-care-blue"><Stethoscope/></div><div><p className="text-xs text-slate-500">Designed around care</p><p className="font-extrabold text-care-navy">People first. Always.</p></div></div></div></div>
        <div><p className="text-xs font-extrabold uppercase tracking-[.2em] text-care-blue">About CareSync</p><h2 className="mt-3 text-3xl font-extrabold leading-tight text-care-navy sm:text-4xl">Built for Better Healthcare Management</h2><p className="mt-5 leading-8 text-slate-600">CareSync brings essential hospital workflows into one organized platform. From appointment coordination to patient records, it helps teams spend less time managing systems and more time focused on care.</p><div className="mt-8 space-y-4">{["Streamlined workflow","Real-time data access","Scalable for any hospital size"].map(t=><div key={t} className="flex items-center gap-3 font-semibold text-care-navy"><span className="grid h-7 w-7 place-items-center rounded-full bg-cyan-50 text-care-cyan"><CheckCircle2 size={17}/></span>{t}</div>)}</div></div>
      </div>
    </section>

    <section id="services" className="container-shell py-20"><div className="rounded-[32px] bg-care-navy px-8 py-14 text-center text-white shadow-2xl shadow-blue-950/15 sm:px-16"><div className="mx-auto mb-5 grid h-14 w-14 place-items-center rounded-2xl bg-white/10 text-care-cyan"><Activity size={28}/></div><h2 className="text-3xl font-extrabold sm:text-4xl">Ready to transform your hospital&apos;s operations?</h2><p className="mx-auto mt-4 max-w-xl leading-7 text-blue-100/75">Bring your care team, appointments and essential workflows together with CareSync.</p><Link href="/login" className="mt-8 inline-flex items-center gap-2 rounded-xl bg-white px-7 py-4 font-bold text-care-blue transition hover:bg-blue-50">Login to CareSync <ArrowRight size={18}/></Link><svg className="ecg-line mt-10" viewBox="0 0 900 42" fill="none" preserveAspectRatio="none"><path d="M0 22H300L318 22L332 7L350 36L369 2L388 22H900" stroke="#29B6C8" strokeWidth="2"/></svg></div></section>
    <footer id="contact" className="border-t border-blue-100 bg-white py-8"><div className="container-shell flex flex-col items-center justify-between gap-4 sm:flex-row"><Logo/><p className="text-sm text-slate-500">© {new Date().getFullYear()} CareSync. Better Care. Together.</p><a href="mailto:support@caresync.example" className="text-sm font-semibold text-care-blue">Contact support</a></div></footer>
  </main>;
}
