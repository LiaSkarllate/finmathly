import { useEffect, useState } from 'react';

import { DURATION_EXIT } from '../timing';

/**
 * Keeps what leaves the screen for the time of its fade-out. `staying` is what to render: the current
 * thing, or the last one for DURATION_EXIT after it became null. `leaving` says that it is fading out.
 */
export function useLeaving<T>(current: T | null): { staying: T | null; leaving: boolean } {
    const [last, setLast] = useState(current);

    useEffect(() => {
        if (current !== null) {
            setLast(current);
            return;
        }
        const wait = setTimeout(() => setLast(null), DURATION_EXIT);
        return () => clearTimeout(wait);
    }, [current]);

    return { staying: current ?? last, leaving: current === null && last !== null };
}
