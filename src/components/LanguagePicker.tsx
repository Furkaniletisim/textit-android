import React, { useState } from 'react';
import { Check, ChevronDown, Globe } from 'lucide-react';
import { SUPPORTED_LANGUAGES } from '../i18n/translations';
import { useI18n } from '../i18n/LanguageContext';

export const LanguageMenu: React.FC<{ className?: string }> = ({ className = '' }) => {
  const { lang, setLang } = useI18n();
  const [open, setOpen] = useState(false);
  const current = SUPPORTED_LANGUAGES.find((l) => l.code === lang) ?? SUPPORTED_LANGUAGES[0];

  return (
    <div className={`relative ${className}`}>
      <button
        type="button"
        onClick={() => setOpen((v) => !v)}
        className="inline-flex items-center gap-1.5 bg-charcoal-surface hover:bg-elevated-card border border-subtle-border rounded-full px-3 py-1.5 text-[12.5px] font-semibold text-ink-primary transition-colors"
      >
        <Globe className="w-3.5 h-3.5 text-cyber-blue" />
        <span>{current.flag}</span>
        <span>{current.nativeName}</span>
        <ChevronDown className="w-3.5 h-3.5 text-ink-tertiary" />
      </button>

      {open && (
        <>
          <div className="fixed inset-0 z-30" onClick={() => setOpen(false)} />
          <div className="absolute right-0 mt-2 z-40 w-52 max-h-72 overflow-y-auto bg-charcoal-surface border border-soft-border rounded-[16px] p-1.5 shadow-2xl">
            {SUPPORTED_LANGUAGES.map((opt) => {
              const active = opt.code === lang;
              return (
                <button
                  key={opt.code}
                  type="button"
                  onClick={() => {
                    setLang(opt.code);
                    setOpen(false);
                  }}
                  className={`w-full flex items-center justify-between gap-2 px-3 py-2 rounded-[11px] text-[13px] transition-colors ${
                    active
                      ? 'bg-cyber-blue-container text-ice-blue font-semibold'
                      : 'text-ink-primary hover:bg-elevated-card'
                  }`}
                >
                  <span className="flex items-center gap-2 truncate">
                    <span>{opt.flag}</span>
                    <span className="truncate">{opt.nativeName}</span>
                  </span>
                  {active && <Check className="w-3.5 h-3.5 text-cyber-blue shrink-0" />}
                </button>
              );
            })}
          </div>
        </>
      )}
    </div>
  );
};

export const LanguageGrid: React.FC = () => {
  const { lang, setLang, t } = useI18n();

  return (
    <section className="bg-charcoal-surface border border-subtle-border rounded-[20px] p-4">
      <div className="flex items-center gap-2 mb-3">
        <Globe className="w-4 h-4 text-cyber-blue" />
        <h2 className="text-[14px] font-semibold text-ink-primary">{t('common.language')}</h2>
      </div>
      <div className="grid grid-cols-2 sm:grid-cols-3 gap-2">
        {SUPPORTED_LANGUAGES.map((opt) => {
          const active = opt.code === lang;
          return (
            <button
              key={opt.code}
              type="button"
              onClick={() => setLang(opt.code)}
              className={`flex items-center justify-between gap-2 px-3 py-2.5 rounded-[12px] border text-left transition-colors ${
                active
                  ? 'bg-cyber-blue-container border-cyber-blue/50 text-ice-blue'
                  : 'bg-deep-obsidian border-subtle-border text-ink-primary hover:bg-elevated-card'
              }`}
            >
              <span className="flex items-center gap-2 min-w-0">
                <span className="text-[15px]">{opt.flag}</span>
                <span className="text-[12.5px] font-semibold truncate">{opt.nativeName}</span>
              </span>
              {active && <Check className="w-3.5 h-3.5 text-cyber-blue shrink-0" />}
            </button>
          );
        })}
      </div>
    </section>
  );
};
