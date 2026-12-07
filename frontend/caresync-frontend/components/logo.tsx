import { Activity, Cross } from "lucide-react";

export function Logo({ light = false }: { light?: boolean }) {
  return <div className="flex items-center gap-2.5">
    <div className="relative grid h-10 w-10 place-items-center rounded-xl bg-care-blue text-white shadow-lg shadow-blue-900/15">
      <Cross size={22} strokeWidth={3} />
      <Activity size={13} className="absolute bottom-1 right-0.5 text-care-cyan" strokeWidth={3} />
    </div>
    <span className={`text-[22px] font-extrabold tracking-tight ${light ? "text-white" : "text-care-navy"}`}>Care<span className="text-care-blue">Sync</span></span>
  </div>;
}
