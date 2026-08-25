package com.xwyyds.scope.support;

import com.xwyyds.scope.other.ValueDomain;

import java.util.*;

import static com.xwyyds.scope.support.PatternDomain.ValueDomainRelationship.*;


/**
 * 模式匹配域
 * <p>{@code 'xxx%'} 与 {@code '%xxx'}与{@code '%xxx%'}
 * <p>实现思路: 为当前值构建正则表达式，设计一个模式匹配者，根据正则判断值是否匹配。
 * <p>SQL中{@code like}匹配规则：{@code %：匹配任意字符（包括零个字符）}, {@code _：匹配单个字符。}
 */
public record PatternDomain<T extends Comparable<T>>(
        String value, boolean negated, char escapeChar
) implements ValueDomain<T> {

    public static final char DEFAULT_ESCAPE_CHAR = '\\';

    @Override
    public boolean isIncluded(ValueDomain<T> target) {//包含、相交、相离

        if (target instanceof PatternDomain<T> tpd) {

            ValueDomainRelationship relationship = LikePatternMatcher.INSTANCE.evaluate(this.value, tpd.value());
            if (relationship == CONTAINS) {
                return this.negated == tpd.negated;
            }
            else if (relationship == OVERLAPS) {
                return false;
            }
            else {
                return this.negated != tpd.negated;
            }
        }
        return false;
    }

    @Override
    public ValueDomain<T> and(ValueDomain<T> target) {
        return null;
    }


    public enum ValueDomainRelationship {
        CONTAINS,//包含
        OVERLAPS,//相交
        DISJOINT,//相离
    }

    public interface PatternMatcher {

        default ValueDomainRelationship evaluate(String current, String target) {
            return evaluate(current, target, DEFAULT_ESCAPE_CHAR);
        }

        ValueDomainRelationship evaluate(String current, String target, char escapeChar);

        boolean isMatch(String s, String p);
    }

    public static class LikePatternMatcher implements PatternMatcher {

        public static final LikePatternMatcher INSTANCE = new LikePatternMatcher();

        private static final int MIN_CHAR = 0;
        private static final int MAX_CHAR = 65535;
        private static final int CHAR_COUNT = MAX_CHAR - MIN_CHAR + 1; // 65536


        @Override
        public ValueDomainRelationship evaluate(String current, String target, char escapeChar) {
            DFA curDfa = compile(current, escapeChar);
            DFA tarDfa = compile(target, escapeChar);

            boolean curContainsTar = contains(curDfa, tarDfa);
            boolean tarContainsCur = contains(tarDfa, curDfa);

            if (curContainsTar) return ValueDomainRelationship.CONTAINS;
            else if (tarContainsCur) return ValueDomainRelationship.OVERLAPS;
            else {
                DFA inter = intersect(curDfa, tarDfa);
                return isEmpty(inter) ? ValueDomainRelationship.DISJOINT : ValueDomainRelationship.OVERLAPS;
            }
        }


        public static DFA compile(String pattern, char escapeChar) {
            List<Map<Integer, Integer>> nfaTrans = new ArrayList<>();
            nfaTrans.add(new HashMap<>());

            int state = 0;
            for (int i = 0; i < pattern.length(); i++) {
                char ch = pattern.charAt(i);
                if (ch == '\\' && i + 1 < pattern.length()) {
                    char next = pattern.charAt(i + 1);
                    if (next == '%' || next == '_' || next == '\\') {
                        // 转义序列：将 next 作为字面量字符
                        char literal = next;
                        int nextState = nfaTrans.size();
                        nfaTrans.add(new HashMap<>());
                        int cIdx = literal - MIN_CHAR;
                        nfaTrans.get(state).put(cIdx, nextState);
                        state = nextState;
                        i++; // 跳过被转义的字符
                    }
                    else {
                        // 非转义序列：\ 本身作为普通字符，不跳过下一个字符
                        int nextState = nfaTrans.size();
                        nfaTrans.add(new HashMap<>());
                        int cIdx = '\\' - MIN_CHAR;
                        nfaTrans.get(state).put(cIdx, nextState);
                        state = nextState;
                        // 注意：此时 i 不增加，下一轮循环将处理 next 字符
                    }
                }
                else if (ch == '%') {
                    // % 通配符：自循环 + ε 转移（同上）
                    for (int c = 0; c < CHAR_COUNT; c++) {
                        nfaTrans.get(state).put(c, state);
                    }
                    int nextState = nfaTrans.size();
                    nfaTrans.add(new HashMap<>());
                    nfaTrans.get(state).put(-1, nextState);
                    state = nextState;
                }
                else if (ch == '_') {
                    // _ 通配符（同上）
                    int nextState = nfaTrans.size();
                    nfaTrans.add(new HashMap<>());
                    for (int c = 0; c < CHAR_COUNT; c++) {
                        nfaTrans.get(state).put(c, nextState);
                    }
                    state = nextState;
                }
                else {
                    // 普通字符
                    int nextState = nfaTrans.size();
                    nfaTrans.add(new HashMap<>());
                    int cIdx = ch - MIN_CHAR;
                    nfaTrans.get(state).put(cIdx, nextState);
                    state = nextState;
                }
            }
            Set<Integer> acceptNFA = new HashSet<>();
            acceptNFA.add(state);

            return addTrapState(nfa2dfa(nfaTrans, 0, acceptNFA));
        }

        private static Set<Integer> epsilonClosure(List<Map<Integer, Integer>> nfaTrans, Set<Integer> states) {
            Set<Integer> closure = new HashSet<>(states);
            Stack<Integer> stack = new Stack<>();
            for (int s : states) stack.push(s);
            while (!stack.isEmpty()) {
                int s = stack.pop();
                Map<Integer, Integer> edges = nfaTrans.get(s);
                if (edges.containsKey(-1)) {
                    int nxt = edges.get(-1);
                    if (!closure.contains(nxt)) {
                        closure.add(nxt);
                        stack.push(nxt);
                    }
                }
            }
            return closure;
        }

        private static DFA nfa2dfa(List<Map<Integer, Integer>> nfaTrans, int startState, Set<Integer> nfaAccept) {
            Set<Set<Integer>> dfaStateSets = new HashSet<>();
            Queue<Set<Integer>> queue = new LinkedList<>();
            Map<Set<Integer>, Integer> setToId = new HashMap<>();

            Set<Integer> startSet = epsilonClosure(nfaTrans, new HashSet<>(Collections.singleton(startState)));
            dfaStateSets.add(startSet);
            queue.add(startSet);
            setToId.put(startSet, 0);
            int startId = 0;

            List<Map<Integer, Integer>> dfaTransList = new ArrayList<>();
            dfaTransList.add(new HashMap<>());
            Set<Integer> dfaAccept = new HashSet<>();
            if (!Collections.disjoint(startSet, nfaAccept)) dfaAccept.add(0);

            while (!queue.isEmpty()) {
                Set<Integer> curSet = queue.poll();
                int curId = setToId.get(curSet);

                for (int c = 0; c < CHAR_COUNT; c++) {
                    Set<Integer> nextSet = new HashSet<>();
                    for (int s : curSet) {
                        if (nfaTrans.get(s).containsKey(c)) {
                            nextSet.add(nfaTrans.get(s).get(c));
                        }
                    }
                    if (nextSet.isEmpty()) continue;
                    nextSet = epsilonClosure(nfaTrans, nextSet);
                    if (!dfaStateSets.contains(nextSet)) {
                        dfaStateSets.add(nextSet);
                        int newId = dfaTransList.size();
                        setToId.put(nextSet, newId);
                        dfaTransList.add(new HashMap<>());
                        queue.add(nextSet);
                        if (!Collections.disjoint(nextSet, nfaAccept)) {
                            dfaAccept.add(newId);
                        }
                    }
                    dfaTransList.get(curId).put(c, setToId.get(nextSet));
                }
            }

            int stateCount = dfaTransList.size();
            int[][] transArray = new int[stateCount][CHAR_COUNT];
            for (int i = 0; i < stateCount; i++) {
                Arrays.fill(transArray[i], -1);
                for (Map.Entry<Integer, Integer> e : dfaTransList.get(i).entrySet()) {
                    transArray[i][e.getKey()] = e.getValue();
                }
            }
            return new DFA(stateCount, startId, dfaAccept, transArray);
        }

        private static DFA complement(DFA dfa) {
            Set<Integer> newAccept = new HashSet<>();
            for (int i = 0; i < dfa.stateCount; i++) {
                if (!dfa.acceptStates.contains(i)) newAccept.add(i);
            }
            return new DFA(dfa.stateCount, dfa.startState, newAccept, dfa.transitions);
        }

        private static DFA intersect(DFA a, DFA b) {
            int states = a.stateCount * b.stateCount;
            int[][] trans = new int[states][CHAR_COUNT];
            for (int i = 0; i < states; i++) Arrays.fill(trans[i], -1);

            Set<Integer> accept = new HashSet<>();
            for (int as = 0; as < a.stateCount; as++) {
                for (int bs = 0; bs < b.stateCount; bs++) {
                    int s = as * b.stateCount + bs;
                    if (a.acceptStates.contains(as) && b.acceptStates.contains(bs)) accept.add(s);
                    for (int c = 0; c < CHAR_COUNT; c++) {
                        int na = a.transitions[as][c];
                        int nb = b.transitions[bs][c];
                        if (na != -1 && nb != -1) trans[s][c] = na * b.stateCount + nb;
                    }
                }
            }
            int start = a.startState * b.stateCount + b.startState;
            return addTrapState(new DFA(states, start, accept, trans));
        }

        private static boolean isEmpty(DFA dfa) {
            boolean[] visited = new boolean[dfa.stateCount];
            Queue<Integer> q = new LinkedList<>();
            q.add(dfa.startState);
            visited[dfa.startState] = true;
            while (!q.isEmpty()) {
                int s = q.poll();
                if (dfa.acceptStates.contains(s)) return false;
                for (int c = 0; c < CHAR_COUNT; c++) {
                    int nxt = dfa.transitions[s][c];
                    if (!visited[nxt]) {
                        visited[nxt] = true;
                        q.add(nxt);
                    }
                }
            }
            return true;
        }

        private static boolean contains(DFA superSet, DFA subSet) {
            DFA comp = complement(superSet);
            DFA inter = intersect(subSet, comp);
            return isEmpty(inter);
        }

        private static class DFA {
            int stateCount;
            int startState;
            Set<Integer> acceptStates;
            int[][] transitions;

            DFA(int stateCount, int startState, Set<Integer> acceptStates, int[][] transitions) {
                this.stateCount = stateCount;
                this.startState = startState;
                this.acceptStates = acceptStates;
                this.transitions = transitions;
            }
        }

        private static DFA addTrapState(DFA dfa) {
            boolean hasMissing = false;
            for (int s = 0; s < dfa.stateCount; s++) {
                for (int c = 0; c < CHAR_COUNT; c++) {
                    if (dfa.transitions[s][c] == -1) {
                        hasMissing = true;
                        break;
                    }
                }
                if (hasMissing) break;
            }
            if (!hasMissing) return dfa;

            int trap = dfa.stateCount;
            int newSize = trap + 1;
            int[][] newTrans = new int[newSize][CHAR_COUNT];
            for (int s = 0; s < dfa.stateCount; s++) {
                for (int c = 0; c < CHAR_COUNT; c++) {
                    int nxt = dfa.transitions[s][c];
                    newTrans[s][c] = (nxt != -1) ? nxt : trap;
                }
            }
            for (int c = 0; c < CHAR_COUNT; c++) {
                newTrans[trap][c] = trap;
            }
            Set<Integer> newAccept = new HashSet<>(dfa.acceptStates);
            return new DFA(newSize, dfa.startState, newAccept, newTrans);
        }

        @Override
        public boolean isMatch(String s, String p) {
            int sRight = s.length();
            int pRight = p.length();

            while (sRight > 0 && pRight > 0 && p.charAt(pRight - 1) != '%') {
                if (charMatch(s.charAt(sRight - 1), p.charAt(pRight - 1))) {
                    --sRight;
                    --pRight;
                }
                else {
                    return false;
                }
            }

            if (pRight == 0) {
                return sRight == 0;
            }

            int sIndex = 0, pIndex = 0;
            int sRecord = -1, pRecord = -1;

            while (sIndex < sRight && pIndex < pRight) {
                if (p.charAt(pIndex) == '%') {
                    ++pIndex;
                    sRecord = sIndex;
                    pRecord = pIndex;
                }
                else if (charMatch(s.charAt(sIndex), p.charAt(pIndex))) {
                    ++sIndex;
                    ++pIndex;
                }
                else if (sRecord != -1 && sRecord + 1 < sRight) {
                    ++sRecord;
                    sIndex = sRecord;
                    pIndex = pRecord;
                }
                else {
                    return false;
                }
            }
            return allIsStar(p, pIndex, pRight - 1);
        }

        boolean charMatch(char current, char target) {
            return current == target || target == '_';
        }

        boolean allIsStar(String p, int from, int to) {
            int index = from;
            while (index <= to) {
                if (p.charAt(index) != '%') {
                    return false;
                }
                ++index;
            }
            return true;
        }
    }

}
