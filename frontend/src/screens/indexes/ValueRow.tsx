import type { ReactNode } from 'react';

import type { IndexValue } from '../../api/types';
import { WhenCell } from '../../components/RecordList';
import { usePreferences } from '../../preferences/Preferences';
import { referenceShown, valueShown } from './values';

export function ValueRow({ value, valueType, children }: { value: IndexValue; valueType: string; children?: ReactNode }) {
    const { language } = usePreferences();
    const monthly = valueType === 'MONTHLY_INDEX_NUMBER';
    return (
        <tr role="row">
            <td role="cell" className="num">{referenceShown(value.referenceDate, monthly, language)}</td>
            <td role="cell" className="r num">{valueShown(value.value, monthly, language)}</td>
            <td role="cell" className="r num">{value.version}</td>
            <WhenCell at={value.updatedAt} by={value.updatedBy} />
            {children}
        </tr>
    );
}
