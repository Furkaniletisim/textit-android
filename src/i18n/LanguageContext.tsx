import React, { createContext, useCallback, useContext, useEffect, useState } from 'react';
import {
  type LanguageCode,
  SUPPORTED_LANGUAGES,
  translate,
  type TranslationKey,
} from './translations';

const LANG_STORAGE_KEY = 'textit_language';

function detectInitialLanguage(): LanguageCode {
  try {
    const saved = localStorage.getItem(LANG_STORAGE_KEY) as LanguageCode | null;
    if (saved && SUPPORTED_LANGUAGES.some((l) => l.code === saved)) {
      return saved;
    }
    const navLang = (navigator.language || 'en').slice(0, 2).toLowerCase();
    const match = SUPPORTED_LANGUAGES.find((l) => l.code === navLang);
    return match ? match.code : 'en';
  } catch {
    return 'en';
  }
}

interface I18nContextValue {
  lang: LanguageCode;
  setLang: (code: LanguageCode) => void;
  t: (key: TranslationKey) => string;
  isRtl: boolean;
}

const I18nContext = createContext<I18nContextValue>({
  lang: 'en',
  setLang: () => {},
  t: (key) => translate('en', key),
  isRtl: false,
});

export const LanguageProvider: React.FC<{ children: React.ReactNode }> = ({
  children,
}) => {
  const [lang, setLangState] = useState<LanguageCode>(() => detectInitialLanguage());

  const setLang = useCallback((code: LanguageCode) => {
    setLangState(code);
    try {
      localStorage.setItem(LANG_STORAGE_KEY, code);
    } catch {
      // ignore storage errors
    }
  }, []);

  const meta = SUPPORTED_LANGUAGES.find((l) => l.code === lang);
  const isRtl = Boolean(meta?.rtl);

  useEffect(() => {
    document.documentElement.lang = lang;
    document.documentElement.dir = isRtl ? 'rtl' : 'ltr';
  }, [lang, isRtl]);

  const t = useCallback((key: TranslationKey) => translate(lang, key), [lang]);

  return (
    <I18nContext.Provider value={{ lang, setLang, t, isRtl }}>
      {children}
    </I18nContext.Provider>
  );
};

export function useI18n(): I18nContextValue {
  return useContext(I18nContext);
}
