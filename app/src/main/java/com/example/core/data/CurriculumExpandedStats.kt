package com.example.core.data

import com.example.core.localization.LText

val extraStatsLessons: List<Lesson> = listOf(
    Lesson(
        id = "s3_combinatorics",
        moduleId = "mod_stats",
        chapter = LText("Chapter 3 · Probability Foundations", "Capitolo 3 · Fondamenti di Probabilità"),
        title = LText("Counting, Permutations & Combinations", "Calcolo Combinatorio: Permutazioni e Combinazioni"),
        summary = LText(
            "Count outcomes systematically using factorials, nPr (order matters), and nCr (order ignored).",
            "Conta gli esiti in modo rigoroso con fattoriali, permutazioni e combinazioni."
        ),
        difficulty = Difficulty.BEGINNER,
        durationMinutes = 8,
        prerequisites = listOf("f9_ratios_percent"),
        objectives = listOf(
            LText("Distinguish permutations (ordered) from combinations (unordered subsets).", "Distinguere permutazioni (ordine conta) da combinazioni (ordine ignorato)."),
            LText("Compute C(n, k) for binomial probabilities and subset selection.", "Calcolare C(n, k) per probabilità binomiali e scelte di sottoinsiemi.")
        ),
        intuition = LText(
            "Before dividing favorable cases by total cases, you must count them accurately! Permutations count arrangements where order changes the result (like a 3-digit PIN). Combinations divide away duplicate orders when selecting teams or subsets (like picking 2 features out of 5).",
            "Prima di dividere casi favorevoli per totali bisogna contarli! Le permutazioni contano gli ordini (come un PIN). Le combinazioni scelgono sottoinsiemi ignorando l'ordine."
        ),
        analogy = LText(
            "Gold/Silver/Bronze podium finishes are Permutations (order matters!). Selecting any 3 committee members from 10 people is a Combination.",
            "Il podio Oro/Argento/Bronzo è una permutazione; scegliere 3 membri di una giuria è una combinazione."
        ),
        formula = "\\binom{n}{k} = \\frac{n!}{k!(n-k)!} \\qquad n! = n(n-1)\\cdots 1",
        symbols = listOf(
            SymbolMeaning("n!", LText("n factorial: ways to arrange n distinct items.", "n fattoriale: modi di ordinare n oggetti.")),
            SymbolMeaning("\\binom{n}{k}", LText("n choose k subsets.", "Combinazioni di n elementi presi a k."))
        ),
        workedExampleTitle = LText("How many 2-feature pairs exist among 5 features?", "Quante coppie di 2 feature esistono su 5?"),
        workedSteps = listOf(
            WorkedStep("Order doesn't matter ({area, rooms} == {rooms, area})", LText("Use combinations C(5, 2).", "Usa le combinazioni C(5, 2).")),
            WorkedStep("5! / (2! · 3!) = (5 × 4) / 2 = 10 pairs", LText("Exactly 10 possible feature pairs.", "Esattamente 10 coppie possibili."))
        ),
        mlConnection = LText(
            "Combinatorial explosion explains why exhaustive feature subset search fails for 100 features (2¹⁰⁰ subsets!) and why Shapley XAI samples subsets intelligently.",
            "L'esplosione combinatoria spiega perché la ricerca esaustiva delle feature fallisce e perché SHAP campiona sottoinsiemi."
        ),
        commonMistake = LText(
            "Dividing by k! unnecessarily or forgetting it when selecting unordered teams!",
            "Dimenticare di dividere per k! quando l'ordine non conta."
        ),
        keyTakeaways = listOf(
            LText("Order matters → Permutations; Order ignored → Combinations.", "Ordine conta → Permutazioni; Ordine irrilevante → Combinazioni.")
        ),
        linkedLab = LabRoute.STATS
    ),
    Lesson(
        id = "s4_cond_prob",
        moduleId = "mod_stats",
        chapter = LText("Chapter 3 · Probability Foundations", "Capitolo 3 · Fondamenti di Probabilità"),
        title = LText("Conditional Probability & Independence", "Probabilità Condizionata e Indipendenza"),
        summary = LText(
            "Narrow your world to event B and understand P(A | B), chain rule of probability, and independence.",
            "Restringi lo spazio campionario all'evento B per capire P(A | B) e l'indipendenza."
        ),
        difficulty = Difficulty.BEGINNER,
        durationMinutes = 8,
        prerequisites = listOf("s3_combinatorics", "s2_prob_bayes"),
        objectives = listOf(
            LText("Compute P(A | B) = P(A ∩ B) / P(B).", "Calcolare P(A | B) = P(A ∩ B) / P(B)."),
            LText("Verify statistical independence via P(A ∩ B) = P(A)·P(B).", "Verificare l'indipendenza con P(A ∩ B) = P(A)·P(B).")
        ),
        intuition = LText(
            "Conditional probability P(A | B) shrinks our universe to ONLY the times B happened, then asks what fraction of those also have A. Events are independent if learning B changes nothing about A.",
            "La probabilità condizionata P(A | B) restringe il mondo ai soli casi in cui B accade, chiedendo quanti contengono A."
        ),
        analogy = LText(
            "Rolling a 4 on a normal die is 1/6. If a friend tells you 'the roll was EVEN' (universe shrinks to {2, 4, 6}), P(4 | even) jumps to 1/3!",
            "Uscire 4 con un dado è 1/6. Se sai già che è PARI ({2, 4, 6}), P(4 | pari) sale a 1/3!"
        ),
        formula = "P(A\\mid B) = \\frac{P(A \\cap B)}{P(B)} \\qquad P(A\\cap B) = P(A)P(B)\\;(\\text{indep.})",
        symbols = listOf(
            SymbolMeaning("A \\cap B", LText("Both A and B happen together.", "Sia A sia B accadono insieme."))
        ),
        workedExampleTitle = LText("Weather & rain alerts", "Meteo e allerte pioggia"),
        workedSteps = listOf(
            WorkedStep("40% days are cloudy, 12% are both cloudy and rainy", LText("P(Cloud) = 0.40, P(Cloud ∩ Rain) = 0.12.", "P(Nuvola) = 0.40, P(Nuvola ∩ Pioggia) = 0.12.")),
            WorkedStep("P(Rain | Cloud) = 0.12 / 0.40 = 0.30 (30%)", LText("Restricting to cloudy days triples baseline rain rate!", "Sulle giornate nuvolose la pioggia è al 30%!"))
        ),
        mlConnection = LText(
            "Autoregressive language models generate text entirely by factoring P(w₁, w₂, w₃) = P(w₁) P(w₂|w₁) P(w₃|w₁,w₂) via the probability chain rule!",
            "Gli LLM generano testo fattorizzando P(w₁..wₙ) con la regola della catena delle probabilità condizionate!"
        ),
        commonMistake = LText(
            "Assuming independent means disjoint (mutually exclusive). Actually, disjoint non-zero events CANNOT be independent: if one occurs, the other is guaranteed NOT to!",
            "Confondere eventi indipendenti con eventi incompatibili (disgiunti): due eventi disgiunti non nulli non sono mai indipendenti!"
        ),
        keyTakeaways = listOf(
            LText("Conditioning updates the denominator to P(B).", "Condizionare cambia il denominatore in P(B).")
        ),
        linkedLab = LabRoute.STATS
    ),
    Lesson(
        id = "s5_random_vars",
        moduleId = "mod_stats",
        chapter = LText("Chapter 4 · Random Variables", "Capitolo 4 · Variabili Casuali"),
        title = LText("Discrete vs Continuous Random Variables", "Variabili Casuali Discrete e Continue"),
        summary = LText(
            "Contrast PMF probabilities with continuous PDF densities (and why exact points have zero probability).",
            "Confronta distribuzioni discrete (PMF) e densità continue (PDF)."
        ),
        difficulty = Difficulty.INTERMEDIATE,
        durationMinutes = 8,
        prerequisites = listOf("s4_cond_prob"),
        objectives = listOf(
            LText("Verify PMF normalization ∑ p(x) = 1.", "Verificare che la somma della PMF faccia 1."),
            LText("Read probability as area under a PDF curve.", "Leggere la probabilità come area sotto la curva PDF.")
        ),
        intuition = LText(
            "A discrete random variable jumps between countable steps (coin flips, class IDs 0/1/2) where each value has an explicit bar height p(x). A continuous variable flows smoothly (height, loss, time), so probability lives in the AREA of an interval rather than one exact decimal point!",
            "Una variabile discreta assume valori contabili (es. classi 0, 1, 2) con somma delle probabilità = 1. Una continua scorre senza salti: la probabilità è l'AREA sotto la curva PDF su un intervallo!"
        ),
        analogy = LText(
            "Stepping stones across a stream (PMF: weight on each stone sums to 1) vs a smooth ramp (PDF: area under the curve equals 1).",
            "Pietre discrete nel ruscello vs una rampa continua dove conta l'area sottesa."
        ),
        formula = "\\sum_x P(X=x) = 1 \\qquad P(a \\le X \\le b) = \\int_a^b f(x)\\,dx",
        symbols = listOf(
            SymbolMeaning("f(x)", LText("Probability density (can exceed 1 on narrow curves!).", "Densità di probabilità (può superare 1 se stretta!)."))
        ),
        workedExampleTitle = LText("Uniform random number on [0, 0.5]", "Numero uniforme su [0, 0.5]"),
        workedSteps = listOf(
            WorkedStep("Width = 0.5, total area must equal 1 → density f(x) = 2.0", LText("Notice density can be > 1 because area = 0.5 × 2 = 1!", "La densità è 2 > 1, ma l'area totale 0,5 × 2 fa 1!")),
            WorkedStep("P(0 ≤ X ≤ 0.2) = 0.2 × 2 = 0.40", LText("Multiply interval width by density height.", "Area del rettangolo = larghezza × altezza."))
        ),
        mlConnection = LText(
            "Softmax outputs a discrete PMF over tokens/classes; Gaussian Diffusion and VAEs model continuous PDFs over latent vectors.",
            "Softmax produce una PMF discreta sui token; VAE e Diffusion modellano PDF continue."
        ),
        commonMistake = LText(
            "Thinking PDF height f(x) must stay below 1. Only the total AREA under f(x) must equal 1!",
            "Credere che una densità PDF f(x) non possa superare 1: è solo l'AREA totale che vale 1!"
        ),
        keyTakeaways = listOf(
            LText("PMF sums to 1; PDF integrates to 1.", "La PMF somma a 1; l'integrale della PDF vale 1.")
        ),
        linkedLab = LabRoute.STATS
    ),
    Lesson(
        id = "s6_expectation_var",
        moduleId = "mod_stats",
        chapter = LText("Chapter 4 · Random Variables", "Capitolo 4 · Variabili Casuali"),
        title = LText("Expected Value & Variance Properties", "Valore Atteso e Proprietà della Varianza"),
        summary = LText(
            "Learn E[X + Y] = E[X] + E[Y] and why scaling by c multiplies variance by c².",
            "Impara E[X + Y] = E[X] + E[Y] e perché scalare di c moltiplica la varianza per c²."
        ),
        difficulty = Difficulty.INTERMEDIATE,
        durationMinutes = 8,
        prerequisites = listOf("s5_random_vars", "csd_variance_std"),
        objectives = listOf(
            LText("Compute probability-weighted expectation E[X] = ∑ x p(x).", "Calcolare E[X] = ∑ x p(x)."),
            LText("Use Var(cX) = c² Var(X) to understand initialization scaling (1/√n)!", "Usare Var(cX) = c² Var(X) per capire l'inizializzazione dei pesi (1/√n)!")
        ),
        intuition = LText(
            "Expected value E[X] is the long-run balance point of a random process. Remarkably, E[X + Y] ALWAYS equals E[X] + E[Y]. And for independent variables, Var(X + Y) = Var(X) + Var(Y), while multiplying X by c scales standard deviation by |c| and variance by c²!",
            "E[X] è la media ponderata a lungo termine. Per variabili indipendenti Var(X + Y) = Var(X) + Var(Y) e Var(cX) = c² Var(X)."
        ),
        analogy = LText(
            "Averaging N independent noisy measurements divides variance by N and noise std by √N — which is why Random Forests average trees!",
            "Mediare N misure rumorose indipendenti divide la varianza per N e l'errore tipico per √N!"
        ),
        formula = "\\mathbb{E}[X] = \\sum_x x\\,p(x),\\qquad \\text{Var}(aX+b)=a^2\\text{Var}(X)",
        symbols = listOf(
            SymbolMeaning("\\mathbb{E}[X]", LText("Theoretical long-run mean.", "Media teorica a lungo termine."))
        ),
        workedExampleTitle = LText("Why Transformers divide Q·Kᵀ by √d_k!", "Perché i Transformer dividono per √d_k!"),
        workedSteps = listOf(
            WorkedStep("Sum of d_k unit-variance terms has Variance = d_k", LText("Independent terms add variances: 1 + 1 + ... = d_k.", "La somma di d_k termini ha varianza d_k.")),
            WorkedStep("Dividing by c = √d_k gives Var = (1/√d_k)² · d_k = 1!", LText("Restores clean unit variance regardless of d_k!", "Riporta la varianza esattamente a 1!"))
        ),
        mlConnection = LText(
            "This single rule Var(aX) = a²Var(X) explains BOTH √d_k attention scaling AND Xavier/He neural weight initialization!",
            "La legge Var(aX) = a²Var(X) spiega sia lo scaling √d_k dell'attenzione sia l'inizializzazione Xavier/He!"
        ),
        commonMistake = LText(
            "Writing Var(2X) = 2·Var(X) instead of 4·Var(X)!",
            "Scrivere Var(2X) = 2·Var(X) invece di 4·Var(X)!"
        ),
        keyTakeaways = listOf(
            LText("Var(aX) = a²Var(X) — constants square when factored out of variance.", "Le costanti escono al quadrato dalla varianza.")
        ),
        linkedLab = LabRoute.STATS
    ),
    Lesson(
        id = "s7_bernoulli_bin",
        moduleId = "mod_stats",
        chapter = LText("Chapter 5 · Classic Distributions", "Capitolo 5 · Distribuzioni Classiche"),
        title = LText("Bernoulli, Binomial & Poisson Models", "Bernoulli, Binomiale e Poisson"),
        summary = LText(
            "Model single yes/no trials, counts of successes out of n attempts, and rare event arrivals.",
            "Modella prove sì/no, conteggi di successi su n tentativi ed eventi rari nel tempo."
        ),
        difficulty = Difficulty.INTERMEDIATE,
        durationMinutes = 8,
        prerequisites = listOf("s3_combinatorics", "s6_expectation_var"),
        objectives = listOf(
            LText("Match real problems to Bernoulli, Binomial, or Poisson.", "Abbinare problemi reali a Bernoulli, Binomiale o Poisson."),
            LText("Compute Binomial probability P(X=k) = C(n,k)pᵏ(1-p)ⁿ⁻ᵏ.", "Calcolare P(X=k) della Binomiale.")
        ),
        intuition = LText(
            "One coin toss (prob p of Heads) is Bernoulli(p). Counting total Heads in n tosses is Binomial(n, p) with mean np. Counting rare arrivals in a fixed window when average rate is λ (emails/min, server errors/hour) is Poisson(λ).",
            "Un singolo esito sì/no è Bernoulli(p). I successi in n prove sono Binomiale(n, p) con media np. Gli arrivi rari in un intervallo fisso sono Poisson(λ)."
        ),
        analogy = LText(
            "Bernoulli = one ad impression (clicked or not); Binomial = total clicks out of 1,000 views; Poisson = clicks arriving per minute.",
            "Bernoulli = singolo click; Binomiale = click su 1.000 visite; Poisson = arrivi per minuto."
        ),
        formula = "P(X=k)=\\binom{n}{k}p^k(1-p)^{n-k} \\qquad P_{\\text{Pois}}(k)=\\frac{\\lambda^k e^{-\\lambda}}{k!}",
        symbols = listOf(
            SymbolMeaning("p", LText("Single-trial success probability.", "Probabilità di successo del singolo evento.")),
            SymbolMeaning("\\lambda", LText("Average count per time/space interval.", "Frequenza media nell'intervallo."))
        ),
        workedExampleTitle = LText("Probability of 2 heads in 3 fair tosses", "Probabilità di 2 teste su 3 lanci equi"),
        workedSteps = listOf(
            WorkedStep("C(3, 2) = 3 arrangements (HHT, HTH, THH)", LText("Count matching sequences.", "3 sequenze possibili.")),
            WorkedStep("3 × (0.5)² × (0.5)¹ = 3/8 = 0.375", LText("37.5% exact probability.", "Probabilità esatta 37,5%."))
        ),
        mlConnection = LText(
            "Binary classification models assume a Bernoulli likelihood (giving Binary Cross-Entropy loss!); count prediction uses Poisson regression.",
            "La classificazione binaria usa verosimiglianza Bernoulli (da cui nasce la BCE loss!); i modelli di conteggio usano Poisson."
        ),
        commonMistake = LText(
            "Forgetting the C(n, k) arrangement multiplier in Binomial probabilities.",
            "Dimenticare il coefficiente binomiale C(n, k) nella formula!"
        ),
        keyTakeaways = listOf(
            LText("Bernoulli = 1 trial; Binomial = n trials; Poisson = rare rate λ.", "Bernoulli = 1 prova; Binomiale = n prove; Poisson = tasso λ.")
        ),
        linkedLab = LabRoute.STATS
    ),
    Lesson(
        id = "s8_clt_sampling",
        moduleId = "mod_stats",
        chapter = LText("Chapter 6 · Inference & Sampling", "Capitolo 6 · Inferenza e Campionamento"),
        title = LText("Central Limit Theorem & Sample Means", "Teorema del Limite Centrale e Medie"),
        summary = LText(
            "Even when raw data is wildly skewed, averages of samples magically form a bell curve!",
            "Anche se i dati grezzi sono asimmetrici, le medie dei campioni formano sempre una campana gaussiana!"
        ),
        difficulty = Difficulty.INTERMEDIATE,
        durationMinutes = 8,
        prerequisites = listOf("s6_expectation_var", "csd_normal_dist"),
        objectives = listOf(
            LText("Distinguish sample distribution from sampling distribution of the mean.", "Distinguere distribuzione dei dati e distribuzione della media campionaria."),
            LText("Compute standard error SE = σ / √n.", "Calcolare l'errore standard SE = σ / √n.")
        ),
        intuition = LText(
            "Take ANY bizarre distribution — dice rolls, website session times, click latencies. Now repeatedly draw n = 50 items and record their average. Plot all those averages: they settle into a clean Normal bell curve centered at μ with narrower width σ / √n!",
            "Prendi una distribuzione qualsiasi. Estrai ripetutamente campioni di taglia n = 50 e calcola la media: l'istogramma delle medie diventa una Normale centrata in μ con deviazione σ / √n!"
        ),
        analogy = LText(
            "One single throw of a 6-sided die is completely flat (uniform). The average of 30 throws clusters tightly around 3.5 in a clean bell shape.",
            "Un singolo dado è uniforme e piatto; la media di 30 lanci forma una campana attorno a 3,5."
        ),
        formula = "\\bar{X}_n \\approx \\mathcal{N}\\left(\\mu,\\; \\frac{\\sigma^2}{n}\\right),\\qquad SE = \\frac{\\sigma}{\\sqrt{n}}",
        symbols = listOf(
            SymbolMeaning("SE", LText("Standard error of the sample mean (shrinks with √n).", "Errore standard della media (cala con √n)."))
        ),
        workedExampleTitle = LText("Shrinking uncertainty by collecting more evaluation samples", "Ridurre l'incertezza su più campioni di test"),
        workedSteps = listOf(
            WorkedStep("At n = 100, SE = σ / 10", LText("Sample mean has 10× smaller spread than individual items.", "La media su 100 dati è 10× più precisa del singolo dato.")),
            WorkedStep("To halve error again, multiply n by 4× (n = 400)", LText("Because √400 = 20 = 2 × 10.", "Perché la precisione migliora con √n!"))
        ),
        mlConnection = LText(
            "CLT explains why mini-batch gradient averages converge smoothly AND why evaluating a model on only 30 test examples gives noisy accuracy estimates.",
            "Il TLC spiega perché le medie sui mini-batch sono stabili e perché un test set troppo piccolo dà accuratezza rumorosa."
        ),
        commonMistake = LText(
            "Expecting 2× more data to cut error bars in half — error shrinks by √n, so halving uncertainty needs 4× more data!",
            "Aspettarsi che raddoppiare i dati dimezzi l'errore: dimezzare l'errore richiede 4× più dati!"
        ),
        keyTakeaways = listOf(
            LText("Averages tend toward Normal as n grows; spread drops like 1/√n.", "Le medie tendono alla Normale con dispersione σ/√n.")
        ),
        linkedLab = LabRoute.STATS
    ),
    Lesson(
        id = "s9_conf_intervals",
        moduleId = "mod_stats",
        chapter = LText("Chapter 6 · Inference & Sampling", "Capitolo 6 · Inferenza e Campionamento"),
        title = LText("Confidence Intervals & Bootstrapping", "Intervalli di Confidenza e Bootstrap"),
        summary = LText(
            "Report an honest uncertainty interval around any model accuracy or mean — with formulas or resampling.",
            "Riporta un intervallo di incertezza onesto attorno a medie o accuratezze di modello."
        ),
        difficulty = Difficulty.INTERMEDIATE,
        durationMinutes = 8,
        prerequisites = listOf("s8_clt_sampling"),
        objectives = listOf(
            LText("Construct a 95% confidence interval mean ± 1.96·SE.", "Costruire un intervallo di confidenza al 95%: media ± 1,96·SE."),
            LText("Understand nonparametric bootstrap resampling for complex metrics like F1.", "Capire il ricampionamento bootstrap per metriche come F1.")
        ),
        intuition = LText(
            "Reporting 'Model accuracy = 84.2%' from a 100-item test set hides how lucky that sample was. A 95% confidence interval adds error bars (say 84.2% ± 7.1%) telling you honestly what range plausible true values occupy. Bootstrap gets these error bars for ANY metric simply by resampling your test predictions with replacement 1,000 times!",
            "Dire 'Accuracy = 84,2%' su 100 casi nasconde l'incertezza. Un intervallo al 95% aggiunge le barre d'errore (± 1,96·SE). Il Bootstrap ottiene intervalli per qualsiasi metrica ricampionando con reinserimento 1.000 volte!"
        ),
        analogy = LText(
            "Instead of claiming exact fish weight is 3.2 kg from a quick bounce, reporting '3.0 to 3.4 kg' communicates honest precision.",
            "Riportare 'tra 3,0 e 3,4 kg' invece di un numero secco comunica l'incertezza reale."
        ),
        formula = "\\text{CI}_{95\\%} = \\bar{x} \\pm 1.96 \\cdot \\frac{s}{\\sqrt{n}}",
        symbols = listOf(
            SymbolMeaning("1.96", LText("Normal critical value enclosing 95% area.", "Valore critico della Normale al 95%."))
        ),
        workedExampleTitle = LText("Accuracy 80% on n = 100 vs n = 1600", "Accuracy 80% su n = 100 vs n = 1600"),
        workedSteps = listOf(
            WorkedStep("n=100: SE = √(0.8·0.2/100) = 0.04 → ±7.8%", LText("Wide interval: 72.2% to 87.8%!", "Intervallo ampio: 72%–88%!")),
            WorkedStep("n=1600: SE = 0.01 → ±2.0%", LText("16× more test examples sharpens CI 4×.", "16× dati riduce l'ampiezza di 4×."))
        ),
        mlConnection = LText(
            "When Model A scores 85.0% and Model B scores 84.1% on 100 test rows, overlapping confidence intervals warn you the difference may just be luck!",
            "Se due modelli fanno 85% e 84% su pochi dati, gli intervalli sovrapposti avvertono che la differenza può essere caso!"
        ),
        commonMistake = LText(
            "Claiming '95% probability the true parameter is inside this fixed interval' — strictly, 95% of repeated experiments capture the parameter inside their intervals.",
            "Attribuire probabilità al parametro fisso invece che alla procedura di campionamento ripetuto."
        ),
        keyTakeaways = listOf(
            LText("Always quote sample size or error bars alongside ML test scores.", "Affianca sempre intervalli di confidenza o N ai punteggi di test.")
        ),
        linkedLab = LabRoute.DIAGNOSTICS
    ),
    Lesson(
        id = "s10_hypothesis_test",
        moduleId = "mod_stats",
        chapter = LText("Chapter 6 · Inference & Sampling", "Capitolo 6 · Inferenza e Campionamento"),
        title = LText("Hypothesis Testing, p-Values & A/B Tests", "Test d'Ipotesi, p-Value e A/B Test"),
        summary = LText(
            "Decide rigorously whether a new model or product change actually improved metrics — or just got lucky.",
            "Decidi rigorosamente se un nuovo modello ha migliorato davvero le metriche o è solo fortuna."
        ),
        difficulty = Difficulty.INTERMEDIATE,
        durationMinutes = 9,
        prerequisites = listOf("s9_conf_intervals"),
        objectives = listOf(
            LText("Define Null Hypothesis H₀, p-value, and significance threshold α.", "Definire Ipotesi Nulla H₀, p-value e soglia α."),
            LText("Spot p-hacking and practical vs statistical significance.", "Riconoscere p-hacking e significatività statistica vs pratica.")
        ),
        intuition = LText(
            "An A/B test assumes by default that Model B is NO different from Model A (the Null Hypothesis H₀). The p-value asks: 'If H₀ were actually true and both models were equal, how surprised would we be to see a gap this big just by coin-flip luck?' Small p (< 0.05) rejects pure luck.",
            "Un A/B test parte dall'ipotesi nulla H₀ che i due modelli siano uguali. Il p-value misura la probabilità di vedere per puro caso una differenza così grande se H₀ fosse vera."
        ),
        analogy = LText(
            "Flipping a coin 10 times and getting 10 Heads (p = 0.001): either a 1-in-1000 miracle happened, or the coin isn't fair!",
            "Ottenere 10 teste su 10 lanci ha p = 0,001: improbabile sia solo fortuna!"
        ),
        formula = "p\\text{-value} = P(|T| \\ge |t_{\\text{obs}}| \\mid H_0)",
        symbols = listOf(
            SymbolMeaning("H_0", LText("Null hypothesis (no real difference).", "Ipotesi nulla (nessuna differenza reale).")),
            SymbolMeaning("\\alpha", LText("False-alarm threshold (commonly 0.05).", "Livello di significatività (es. 0,05)."))
        ),
        workedExampleTitle = LText("Evaluating A/B click-through test", "Valutare un A/B test sui click"),
        workedSteps = listOf(
            WorkedStep("Baseline 10.0%, Candidate 10.9%, p = 0.012", LText("Since 0.012 < 0.05, difference is unlikely pure noise.", "Poiché 0,012 < 0,05 è improbabile sia solo rumore.")),
            WorkedStep("With 10 million users, even +0.01% gives p < 0.001!", LText("Tiny meaningless gains can look 'statistically significant' at huge N!", "Con milioni di utenti anche guadagni inutili danno p basso!"))
        ),
        mlConnection = LText(
            "Used daily in online A/B tests of recommender models, latency regressions, and LLM prompt evaluations.",
            "Usato quotidianamente negli A/B test online di modelli, raccomandazioni e valutazioni LLM."
        ),
        commonMistake = LText(
            "Thinking p = 0.03 means 'there is a 3% chance H₀ is true' or running 20 metrics until one hits p < 0.05 (multiple-testing trap!).",
            "Pensare che p = 0,03 sia P(H₀ vero), o provare 20 test finché uno scende sotto 0,05!"
        ),
        keyTakeaways = listOf(
            LText("Low p-value casts doubt on pure-chance H₀, but check effect size too!", "p basso smentisce il puro caso, ma verifica sempre l'ampiezza reale del guadagno.")
        ),
        linkedLab = LabRoute.DIAGNOSTICS
    ),
    Lesson(
        id = "s11_mle_map",
        moduleId = "mod_stats",
        chapter = LText("Chapter 7 · Statistical Learning", "Capitolo 7 · Apprendimento Statistico"),
        title = LText("Maximum Likelihood (MLE) & MAP", "Massima Verosimiglianza (MLE) e MAP"),
        summary = LText(
            "Uncover why minimizing MSE and Cross-Entropy mathematically equals finding the most likely model parameters!",
            "Scopri perché minimizzare MSE e Cross-Entropy equivale a trovare i parametri più verosimili!"
        ),
        difficulty = Difficulty.ADVANCED,
        durationMinutes = 9,
        prerequisites = listOf("s2_prob_bayes", "f4_logs_exp"),
        objectives = listOf(
            LText("Turn product of likelihoods into log-likelihood sums.", "Trasformare prodotti di verosimiglianza in somme di log-verosimiglianza."),
            LText("See how adding a Gaussian prior in MAP creates L2 regularization!", "Vedere come un prior gaussiano nella stima MAP genera la regolarizzazione L2!")
        ),
        intuition = LText(
            "Maximum Likelihood (MLE) asks: 'Which parameter values θ make our observed training data MOST probable?' Taking -ln() turns multiplying tiny probabilities across 10,000 samples into adding positive losses (NLL). Adding a prior P(θ) gives MAP — which literally turns into Ridge L2 regularization!",
            "MLE cerca i parametri θ che rendono più probabili i dati osservati. Applicando -ln(), il prodotto diventa somma di loss (NLL). Aggiungere un prior P(θ) produce MAP: esattamente la regolarizzazione L2!"
        ),
        analogy = LText(
            "If you pull 8 Red and 2 Blue marbles from a hidden bag, MLE guesses 80% Red; MAP nudges that guess slightly toward your prior expectation of 50/50.",
            "Estratte 8 biglie rosse e 2 blu, MLE stima 80% rosse; MAP bilancia la stima col tuo prior."
        ),
        formula = "\\hat{\\theta}_{\\text{MLE}} = \\arg\\min_\\theta \\sum_{i=1}^n -\\ln P(y_i\\mid x_i,\\theta)",
        symbols = listOf(
            SymbolMeaning("NLL", LText("Negative log-likelihood (= Cross-Entropy / MSE!).", "Log-verosimiglianza negativa."))
        ),
        workedExampleTitle = LText("Unifying probability and loss functions", "Unificare probabilità e funzioni di loss"),
        workedSteps = listOf(
            WorkedStep("Gaussian noise assumption → -ln P ∝ (y - ŷ)² (MSE!)", LText("Minimizing MSE IS Gaussian MLE!", "Minimizzare MSE è MLE gaussiana!")),
            WorkedStep("Bernoulli probability → -ln P = -[y ln p + (1-y) ln(1-p)] (BCE!)", LText("Minimizing cross-entropy IS Bernoulli MLE!", "Minimizzare cross-entropy è MLE di Bernoulli!"))
        ),
        mlConnection = LText(
            "Every standard deep learning loss function has a clean probabilistic twin via MLE and MAP.",
            "Ogni grande funzione di loss ha un equivalente probabilistico preciso tramite MLE e MAP."
        ),
        commonMistake = LText(
            "Multiplying raw probabilities 0.8 × 0.7 × ... × 0.6 in floating-point code causes instant underflow to 0.0 — always sum log-probabilities!",
            "Moltiplicare migliaia di probabilità senza log causa underflow a 0.0!"
        ),
        keyTakeaways = listOf(
            LText("Maximize log-likelihood = Minimize NLL loss.", "Massimizzare log-verosimiglianza = Minimizzare loss NLL.")
        ),
        linkedLab = LabRoute.ML_REGRESSION
    ),
    Lesson(
        id = "s12_info_theory",
        moduleId = "mod_stats",
        chapter = LText("Chapter 7 · Information Theory", "Capitolo 7 · Teoria dell'Informazione"),
        title = LText("Entropy, Cross-Entropy & KL Divergence", "Entropia, Cross-Entropy e Divergenza KL"),
        summary = LText(
            "Measure uncertainty in bits, message-length surprises, and distance between probability distributions.",
            "Misura l'incertezza in bit, la sorpresa e la distanza tra distribuzioni di probabilità."
        ),
        difficulty = Difficulty.ADVANCED,
        durationMinutes = 9,
        prerequisites = listOf("s7_bernoulli_bin", "f4_logs_exp"),
        objectives = listOf(
            LText("Compute Shannon entropy H(p) of a discrete distribution.", "Calcolare l'entropia di Shannon H(p)."),
            LText("Decompose Cross-Entropy H(p, q) = H(p) + KL(p ‖ q).", "Scomporre Cross-Entropy = Entropia + KL Divergence.")
        ),
        intuition = LText(
            "Entropy H(p) measures average surprise: a biased 100%-Heads coin holds 0 bits of uncertainty (H = 0), while a fair 50/50 coin maximizes uncertainty (H = 1 bit). Cross-entropy measures the surprise using your model's wrong beliefs q instead of truth p — the extra penalty is KL Divergence KL(p ‖ q) ≥ 0!",
            "L'entropia H(p) misura l'incertezza media (0 bit se certo, 1 bit per moneta equa). La Cross-Entropy aggiunge alla vera entropia l'extra-penalità dovuta al modello q, cioè la KL Divergence!"
        ),
        analogy = LText(
            "Packing abbreviations optimized for English (p) vs using Italian frequencies (q): the wasted extra bits per word are KL Divergence!",
            "Usare un codice compresso sbagliato rispetto alla vera frequenza costa bit extra: la divergenza KL!"
        ),
        formula = "H(p, q) = -\\sum_i p_i \\ln(q_i) = H(p) + D_{\\text{KL}}(p\\parallel q)",
        symbols = listOf(
            SymbolMeaning("H(p)", LText("Intrinsic entropy of true distribution p.", "Entropia intrinseca della distribuzione vera.")),
            SymbolMeaning("D_{\\text{KL}}", LText("Non-negative penalty when q differs from p.", "Penalità sempre ≥ 0 quando q differisce da p."))
        ),
        workedExampleTitle = LText("50/50 coin vs 90/10 coin entropy (base 2)", "Entropia moneta 50/50 vs 90/10"),
        workedSteps = listOf(
            WorkedStep("H(0.5, 0.5) = -(0.5·(-1) + 0.5·(-1)) = 1.0 bit", LText("Maximum binary uncertainty!", "Massima incertezza binaria!")),
            WorkedStep("H(0.9, 0.1) ≈ 0.47 bits", LText("Much more predictable, lower entropy.", "Molto più prevedibile, entropia inferiore."))
        ),
        mlConnection = LText(
            "Cross-entropy trains classifiers and LLMs; KL divergence regularizes VAEs and keeps RLHF/GRPO fine-tuned LLMs from drifting too far from base behavior!",
            "Cross-entropy allena classificatori e LLM; la KL divergence regola VAE e allineamento RLHF!"
        ),
        commonMistake = LText(
            "Assuming KL(p ‖ q) equals KL(q ‖ p). It is asymmetric — NOT a symmetric distance metric!",
            "Credere che KL(p ‖ q) sia simmetrica come KL(q ‖ p): non lo è!"
        ),
        keyTakeaways = listOf(
            LText("Minimizing Cross-Entropy pushes model q directly toward truth p.", "Minimizzare Cross-Entropy avvicina q alla verità p."),
            LText("KL(p ‖ q) = 0 iff distributions match identically.", "KL = 0 se e solo se p e q sono identiche.")
        ),
        linkedLab = LabRoute.ML_CLASSIFY,
        check = KnowledgeCheck(
            question = LText("When is KL Divergence D_KL(p ‖ q) equal to 0?", "Quando la Divergenza KL D_KL(p ‖ q) è uguale a 0?"),
            options = listOf(LText("When distributions p and q are identical", "Quando le distribuzioni p e q sono identiche"), LText("When p and q never overlap", "Quando p e q non si sovrappongono"), LText("Always 0.5", "Sempre 0,5")),
            correctIndex = 0,
            hint = LText("KL measures extra surprise caused by mismatch.", "KL misura la sorpresa extra dovuta alla differenza tra p e q."),
            explanation = LText("If q equals p everywhere, ln(p_i/q_i) = ln(1) = 0 everywhere, giving KL = 0.", "Se q = p ovunque, ln(1) = 0 quindi KL = 0.")
        )
    )
)
