import type { ModalityRules } from '../../api/types';
import { ReadOnlyGrid } from '../../components/Record';
import { usePreferences } from '../../preferences/Preferences';
import { CATEGORY, DAY_COUNT, TEXT } from '../../text/common';
import type { Pair } from '../../text/language';
import { cutRuleText, inputLimitText } from '../../text/rules';
import { SECURITY } from '../../text/securities';

type Rules = Pick<
    ModalityRules,
    'category' | 'contractualRateDayCountConvention' | 'marketRateDayCountConvention' | 'hasContractualRate' | 'inputDecimalPlaces' | 'intermediateCutRule' | 'intermediateDecimalPlaces' | 'outputCutRule' | 'outputDecimalPlaces'
>;

export function ModalityRulesView({ rules }: { rules: Rules }) {
    const { t, language } = usePreferences();
    const conventions: [Pair, string][] = [];
    if (rules.hasContractualRate && rules.contractualRateDayCountConvention) conventions.push([TEXT.contractualRateLower, rules.contractualRateDayCountConvention]);
    if (rules.category === 'FIXED_RATE' && rules.marketRateDayCountConvention) conventions.push([TEXT.marketRateLower, rules.marketRateDayCountConvention]);
    return (
        <div className="rules">
            <ReadOnlyGrid
                items={[
                    { label: t(TEXT.category), value: t(CATEGORY[rules.category]), tip: 'category' as const },
                    ...conventions.map(([name, value], k) => ({
                        label: t(SECURITY.dayCountOf) + t(name),
                        value: t(DAY_COUNT[value]),
                        tip: k ? undefined : ('daycount' as const),
                    })),
                    { label: t(TEXT.inputLimit), value: inputLimitText(rules.inputDecimalPlaces, language), tip: 'input' as const },
                    { label: t(TEXT.intermediateCutRule), value: cutRuleText(rules.intermediateCutRule, rules.intermediateDecimalPlaces, language), tip: 'inter' as const },
                    { label: t(TEXT.outputCutRule), value: cutRuleText(rules.outputCutRule, rules.outputDecimalPlaces, language), tip: 'output' as const },
                ]}
            />
        </div>
    );
}
