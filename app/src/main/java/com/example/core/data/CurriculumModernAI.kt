package com.example.core.data

import com.example.core.localization.LText

val moduleCnn = CurriculumModule(
    id = "mod_cnn",
    stageNumber = 8,
    title = LText("Convolutional Neural Networks", "Reti Neurali Convoluzionali (CNN)"),
    subtitle = LText("Filters, feature maps, pooling & vision tensors", "Filtri, feature map, pooling e tensori visivi"),
    difficulty = Difficulty.INTERMEDIATE,
    lessons = listOf(
        Lesson(
            id = "cnn_conv",
            moduleId = "mod_cnn",
            chapter = LText("Module 9 · CNNs", "Modulo 9 · CNN"),
            title = LText("Convolution, Kernels & Feature Maps", "Convoluzione, Kernel e Feature Map"),
            summary = LText(
                "How sliding 3×3 filters detect edges, textures and shapes across images.",
                "Come i filtri scorrevoli 3×3 rilevano bordi, texture e forme nelle immagini."
            ),
            difficulty = Difficulty.INTERMEDIATE,
            durationMinutes = 14,
            prerequisites = listOf("nn1_neurons_activations"),
            objectives = listOf(
                LText("Compute a 2D convolution output cell by hand.", "Calcolare a mano una cella di convoluzione 2D."),
                LText("Predict feature-map size from stride and padding.", "Prevedere la dimensione della feature map da stride e padding.")
            ),
            intuition = LText(
                "Instead of connecting every pixel to every neuron, a CNN slides a tiny shared stamp (kernel) across the image. Wherever the pattern matches the stamp (like a vertical edge), the output lights up with a high number!",
                "Invece di collegare ogni pixel a ogni neurone, una CNN fa scorrere un piccolo filtro condiviso (kernel) sull'immagine. Dove il pattern coincide con il filtro (es. un bordo verticale), l'uscita si accende!"
            ),
            analogy = LText(
                "Imagine sliding a magnifying glass with a drawn cross across a newspaper page and rating at each stop how closely the ink matches your template.",
                "Immagina di far scorrere una lente con una sagoma disegnata sopra una pagina di giornale e segnare quanto ogni zona assomiglia alla sagoma."
            ),
            formula = "(I * K)(i,j) = \\sum_{m}\\sum_{n} I(iS+m,\\,jS+n)\\,K(m,n) \\qquad O = \\left\\lfloor \\frac{W - K + 2P}{S} \\right\\rfloor + 1",
            symbols = listOf(
                SymbolMeaning("I", LText("Input image matrix (or padded tensor).", "Matrice dell'immagine di input.")),
                SymbolMeaning("K", LText("Small learnable filter/kernel (e.g., 3×3).", "Piccolo filtro/kernel addestrabile.")),
                SymbolMeaning("S, P", LText("Stride (step size) and zero-padding border.", "Stride (passo) e padding di zeri."))
            ),
            workedExampleTitle = LText("Output size check", "Verifica dimensione output"),
            workedSteps = listOf(
                WorkedStep("W = 6, K = 3, P = 0, S = 1", LText("No padding, slide by 1 pixel.", "Nessun padding, passo 1 pixel.")),
                WorkedStep("O = (6 - 3 + 0) / 1 + 1 = 4", LText("Produces a 4×4 feature map.", "Produce una feature map 4×4.")),
                WorkedStep("P = 1 \\implies O = (6 - 3 + 2)/1 + 1 = 6", LText("Padding=1 preserves spatial size!", "Padding=1 mantiene la dimensione!"))
            ),
            numpy = NumPySnippet(
                "out = np.zeros((4, 4))\nfor r in range(4):\n    for c in range(4):\n        out[r, c] = np.sum(img[r:r+3, c:c+3] * kernel)",
                LText("Multiply element-wise and sum for each window.", "Moltiplicazione elemento per elemento e somma su ogni finestra.")
            ),
            mlConnection = LText(
                "Early CNN layers learn edge detectors; deeper layers combine edges into eyes, wheels, or letters while keeping parameter counts dramatically smaller than dense networks.",
                "I primi strati apprendono bordi; gli strati profondi combinano i bordi in occhi, ruote o lettere usando molti meno parametri."
            ),
            commonMistake = LText(
                "Forgetting that convolution shares the SAME kernel weights across every spatial position — that translation equivariance is what makes CNNs efficient.",
                "Dimenticare che la convoluzione condivide gli stessi pesi su tutta l'immagine."
            ),
            keyTakeaways = listOf(
                LText("Convolution = slide kernel, multiply-accumulate, record score.", "Convoluzione = scorri filtro, moltiplica-somma, registra punteggio."),
                LText("Stride shrinks output; padding preserves border pixels.", "Stride riduce l'output; padding preserva i bordi.")
            ),
            linkedLab = LabRoute.CNN,
            check = KnowledgeCheck(
                LText("Input width W=8, kernel K=3, padding P=0, stride S=1. What is output width O?", "Input W=8, kernel K=3, padding P=0, stride S=1. Quanto vale O?"),
                listOf(LText("5", "5"), LText("6", "6"), LText("8", "8")),
                1,
                LText("Apply (W − K + 2P)/S + 1.", "Applica (W − K + 2P)/S + 1."),
                LText("(8 − 3 + 0)/1 + 1 = 6.", "(8 − 3 + 0)/1 + 1 = 6.")
            )
        ),
        Lesson(
            id = "cnn_pooling",
            moduleId = "mod_cnn",
            chapter = LText("Module 9 · CNNs", "Modulo 9 · CNN"),
            title = LText("Pooling & CNN Tensor Shapes", "Pooling e Dimensioni dei Tensori CNN"),
            summary = LText(
                "Downsample feature maps safely and trace tensor shapes from pixels to logits.",
                "Riduci le feature map e traccia le forme dei tensori dai pixel ai logit."
            ),
            difficulty = Difficulty.INTERMEDIATE,
            durationMinutes = 11,
            prerequisites = listOf("cnn_conv"),
            objectives = listOf(
                LText("Compare Max Pooling vs Average Pooling.", "Confrontare Max Pooling e Average Pooling."),
                LText("Count trainable parameters in a Conv layer.", "Contare i parametri di uno strato Conv.")
            ),
            intuition = LText(
                "Pooling summarizes each small 2×2 patch into one number. Max pooling keeps the strongest detected feature; average pooling blends the region smoothly. That shrinks memory and makes predictions robust to tiny shifts.",
                "Il pooling riassume ogni riquadro 2×2 in un solo numero. Il max pooling conserva il segnale più forte; l'average pooling media la regione."
            ),
            analogy = LText(
                "Zooming out on a satellite map: instead of listing every single tree, each block reports 'tallest tree height' (max) or 'average greenness' (average).",
                "Come allontanare lo zoom su una mappa: ogni quartiere riporta l'edificio più alto (max) o l'altezza media (avg)."
            ),
            formula = "\\text{Params}_{\\text{conv}} = (K_H \\cdot K_W \\cdot C_{\\text{in}} + 1) \\cdot C_{\\text{out}}",
            workedSteps = listOf(
                WorkedStep("32 \\times 32 \\times 3 \\xrightarrow{\\text{Conv }3\\times 3, 8} 30 \\times 30 \\times 8", LText("8 filters produce 8 feature channels.", "8 filtri producono 8 canali.")),
                WorkedStep("30 \\times 30 \\times 8 \\xrightarrow{\\text{Pool }2\\times 2} 15 \\times 15 \\times 8", LText("Pooling halves height and width with 0 learned parameters.", "Il pooling dimezza H e W senza parametri."))
            ),
            mlConnection = LText(
                "Knowing exact tensor shapes prevents 90% of bugs when building image classifiers in PyTorch or TensorFlow.",
                "Conoscere le forme dei tensori evita il 90% degli errori nei classificatori di immagini."
            ),
            commonMistake = LText(
                "Thinking pooling has learnable weights — standard Max/Avg pooling has zero trainable parameters.",
                "Pensare che il pooling abbia pesi addestrabili: ha zero parametri."
            ),
            keyTakeaways = listOf(
                LText("Pooling reduces H×W while keeping channels C unchanged.", "Il pooling riduce H×W lasciando invariati i canali C."),
                LText("Each conv filter adds +1 bias parameter.", "Ogni filtro conv include +1 bias.")
            ),
            linkedLab = LabRoute.CNN,
            check = KnowledgeCheck(
                LText("How many parameters are in a 2×2 Max Pooling layer?", "Quanti parametri ha uno strato Max Pooling 2×2?"),
                listOf(LText("0", "0"), LText("4", "4"), LText("2", "2")),
                0,
                LText("Does Max Pooling multiply by weights?", "Il Max Pooling moltiplica per pesi?"),
                LText("Max Pooling simply selects the largest value — zero learnable parameters.", "Il Max Pooling sceglie solo il valore massimo: zero parametri.")
            )
        )
    )
)

val moduleTransformers = CurriculumModule(
    id = "mod_transformers",
    stageNumber = 9,
    title = LText("Transformers & Attention", "Transformer e Attenzione"),
    subtitle = LText("Tokens, embeddings, Q/K/V, causal mask & decoding", "Token, embedding, Q/K/V, maschera causale e decodifica"),
    difficulty = Difficulty.ADVANCED,
    lessons = listOf(
        Lesson(
            id = "tr_tokens_emb",
            moduleId = "mod_transformers",
            chapter = LText("Module 10 · Transformers", "Modulo 10 · Transformer"),
            title = LText("Tokenization, Embeddings & Position", "Tokenizzazione, Embedding e Posizione"),
            summary = LText(
                "How text becomes numerical vectors that carry both meaning and word order.",
                "Come il testo diventa vettori numerici con significato e ordine delle parole."
            ),
            difficulty = Difficulty.INTERMEDIATE,
            durationMinutes = 14,
            prerequisites = listOf("la2_dot_product"),
            objectives = listOf(
                LText("Explain subword tokenization and special tokens.", "Spiegare tokenizzazione subword e token speciali."),
                LText("Add sinusoidal positional encoding to embeddings.", "Sommare il positional encoding sinusoidale agli embedding.")
            ),
            intuition = LText(
                "Models cannot read letters directly. First we split text into reusable chunks called tokens, map each ID to a dense meaning vector (embedding), and add a sinusoidal wave encoding WHERE the token sits in the sentence.",
                "I modelli non leggono le lettere direttamente. Prima dividiamo il testo in token, poi mappiamo ogni ID a un vettore di significato (embedding) e sommiamo una firma posizionale."
            ),
            analogy = LText(
                "Think of sheet music: each chord is the meaning (embedding), and its measure number on the staff is its positional encoding!",
                "Come uno spartito: l'accordo è il significato (embedding), e la battuta sul pentagramma è la posizione!"
            ),
            formula = "X_0[t] = E(\\text{id}_t) + PE(t) \\qquad PE_{(pos,2i)} = \\sin\\left(\\frac{pos}{10000^{2i/d}}\\right)",
            workedSteps = listOf(
                WorkedStep("\"attention\" \\to \\text{id}=21", LText("Lookup dense vector E[21].", "Recupera il vettore denso E[21].")),
                WorkedStep("\\cos(\\theta) = \\frac{\\vec{a}\\cdot\\vec{b}}{\\|\\vec{a}\\|\\,\\|\\vec{b}\\|}", LText("Similar words point in nearby directions!", "Parole simili puntano in direzioni vicine!"))
            ),
            mlConnection = LText(
                "Every modern LLM (GPT, Gemini, Llama) starts with this exact Token ID → Embedding + Position pipeline.",
                "Ogni LLM moderno inizia esattamente da Token ID → Embedding + Posizione."
            ),
            commonMistake = LText(
                "Assuming self-attention knows word order automatically — without positional encoding, a Transformer treats a sentence like an unordered bag of words.",
                "Pensare che la self-attention conosca l'ordine delle parole senza positional encoding."
            ),
            keyTakeaways = listOf(
                LText("Subword tokens balance vocabulary size and unknown words.", "I token subword bilanciano dimensione del vocabolario e parole nuove."),
                LText("Positional encoding restores order to parallel attention.", "Il positional encoding ripristina l'ordine nell'attenzione parallela.")
            ),
            linkedLab = LabRoute.EMBEDDINGS,
            check = KnowledgeCheck(
                LText("Why do Transformers add positional encoding to token embeddings?", "Perché i Transformer sommano il positional encoding agli embedding?"),
                listOf(LText("To shrink vector size", "Per ridurre i vettori"), LText("To encode token order", "Per codificare l'ordine dei token"), LText("To replace softmax", "Per sostituire softmax")),
                1,
                LText("Think about 'dog bites man' vs 'man bites dog'.", "Pensa a 'il cane morde l'uomo' vs 'l'uomo morde il cane'."),
                LText("Self-attention is permutation-invariant unless position info is injected.", "La self-attention ignora l'ordine senza informazione posizionale.")
            )
        ),
        Lesson(
            id = "tr_attention",
            moduleId = "mod_transformers",
            chapter = LText("Module 10 · Transformers", "Modulo 10 · Transformer"),
            title = LText("Self-Attention, Q/K/V & Causal Mask", "Self-Attention, Q/K/V e Maschera Causale"),
            summary = LText(
                "Understand Queries, Keys, Values, scaling by √dₖ, and decoder masking.",
                "Comprendi Query, Key, Value, la scala √dₖ e la maschera causale del decoder."
            ),
            difficulty = Difficulty.ADVANCED,
            durationMinutes = 16,
            prerequisites = listOf("tr_tokens_emb"),
            objectives = listOf(
                LText("Compute scaled dot-product attention weights.", "Calcolare i pesi di attenzione scalata."),
                LText("Explain why we divide by √dₖ and mask future tokens.", "Spiegare perché si divide per √dₖ e si mascherano i token futuri.")
            ),
            intuition = LText(
                "Every token creates three vectors: a Query (what I'm looking for), a Key (what I offer), and a Value (my message). We score compatibility with Q·Kᵀ, normalize with softmax, and take a weighted blend of Values.",
                "Ogni token genera tre vettori: Query (cosa cerco), Key (cosa offro) e Value (cosa trasmetto). Misuriamo la compatibilità con Q·Kᵀ, normalizziamo con softmax e combiniamo i Value."
            ),
            analogy = LText(
                "Searching YouTube: your search bar text is the Query, video titles are the Keys, and the actual video contents are the Values you watch!",
                "Cercare su un archivio: la ricerca è la Query, i titoli sono le Key, e il contenuto che leggi è il Value!"
            ),
            formula = "\\Attention(Q,K,V) = \\softmax\\left(\\frac{QK^T}{\\sqrt{d_k}} + M\\right)V",
            symbols = listOf(
                SymbolMeaning("Q, K, V", LText("Projected Query, Key, Value matrices.", "Matrici proiettate Query, Key e Value.")),
                SymbolMeaning("√dₖ", LText("Prevents huge dot products from saturating softmax.", "Evita prodotti enormi che saturano la softmax.")),
                SymbolMeaning("M", LText("Causal mask setting future entries (j > i) to −∞.", "Maschera causale che imposta j > i a −∞."))
            ),
            workedSteps = listOf(
                WorkedStep("QK^T / \\sqrt{d_k}", LText("Higher alignment produces larger pre-softmax logit.", "Maggiore allineamento produce logit più alti.")),
                WorkedStep("j > i \\implies -\\infty \\xrightarrow{\\softmax} 0", LText("Decoder tokens cannot peek at future answers.", "I token futuri hanno peso esattamente 0."))
            ),
            mlConnection = LText(
                "Multi-head attention runs several Q/K/V heads in parallel so one head can track grammar while another tracks pronoun references.",
                "La multi-head attention esegue più teste in parallelo: una segue la grammatica, un'altra i riferimenti."
            ),
            commonMistake = LText(
                "Masking with 0 instead of −∞ before softmax — exp(0)=1 leaks future information!",
                "Mascherare con 0 invece di −∞ prima della softmax: exp(0)=1 fa trapelare il futuro!"
            ),
            keyTakeaways = listOf(
                LText("Attention dynamically weights context for every token.", "L'attenzione pesa dinamicamente il contesto di ogni token."),
                LText("Causal mask uses −∞ before softmax so weights become 0.", "La maschera causale usa −∞ prima di softmax.")
            ),
            linkedLab = LabRoute.TRANSFORMERS,
            check = KnowledgeCheck(
                LText("Why does causal attention put −∞ (not 0) on future tokens before softmax?", "Perché la maschera causale usa −∞ (non 0) prima di softmax?"),
                listOf(LText("exp(−∞) = 0", "exp(−∞) = 0"), LText("To make weights negative", "Per rendere i pesi negativi"), LText("To save RAM", "Per risparmiare RAM")),
                0,
                LText("What is exp(0) vs exp(−∞)?", "Quanto vale exp(0) rispetto a exp(−∞)?"),
                LText("Because softmax applies exp(x): exp(−∞)=0 completely blocks future tokens.", "Perché exp(−∞)=0 azzera completamente i token futuri.")
            )
        ),
        Lesson(
            id = "tr_decoding",
            moduleId = "mod_transformers",
            chapter = LText("Module 10 · Transformers", "Modulo 10 · Transformer"),
            title = LText("LayerNorm, FFN & Autoregressive Decoding", "LayerNorm, FFN e Decodifica Autoregressiva"),
            summary = LText(
                "Residual connections, feed-forward layers, temperature, top-K and top-P sampling.",
                "Connessioni residue, FFN, temperatura e campionamento top-K / top-P."
            ),
            difficulty = Difficulty.ADVANCED,
            durationMinutes = 14,
            prerequisites = listOf("tr_attention"),
            objectives = listOf(
                LText("Explain how residuals + LayerNorm stabilize deep blocks.", "Spiegare come residui + LayerNorm stabilizzano i blocchi."),
                LText("Tune temperature, top-K, and top-P decoding.", "Regolare temperatura, top-K e top-P.")
            ),
            intuition = LText(
                "After attention gathers context, a residual shortcut adds the input back so gradients flow effortlessly, LayerNorm centers activations, and a Feed-Forward network transforms each token. Finally, decoding samples the next token using temperature/top-K/top-P.",
                "Dopo l'attenzione, una connessione residua mantiene vivo il gradiente, LayerNorm stabilizza i valori e la rete FFN trasforma ogni token. Infine, la decodifica sceglie il token successivo."
            ),
            analogy = LText(
                "Temperature is like a creativity dial: T≈0.2 plays it safe with the most obvious word; T≈1.5 explores surprising creative choices!",
                "La temperatura è la manopola della creatività: T basso è prudente, T alto esplora scelte sorprendenti!"
            ),
            formula = "p_i = \\frac{e^{z_i / T}}{\\sum_j e^{z_j / T}} \\qquad x' = \\LayerNorm(x + \\Attention(x))",
            workedSteps = listOf(
                WorkedStep("T \\to 0 \\implies \\text{greedy argmax}", LText("Top logit dominates nearly 100%.", "Il logit massimo domina quasi al 100%.")),
                WorkedStep("\\text{Top-}P: \\sum p_i \\ge P", LText("Nucleus sampling keeps only the smallest high-probability core.", "Mantiene solo il nucleo più probabile."))
            ),
            mlConnection = LText(
                "Every chatbot generates answers one token at a time using this exact decoding loop.",
                "Ogni modello generativo produce testo un token alla volta con questo esatto ciclo."
            ),
            commonMistake = LText(
                "Expecting greedy decoding (T→0) to always produce the most natural writing — it often repeats itself.",
                "Aspettarsi che la decodifica greedy produca sempre testo naturale: spesso diventa ripetitiva."
            ),
            keyTakeaways = listOf(
                LText("Lower T sharpens probabilities; higher T flattens them.", "T più bassa concentra le probabilità; T più alta le appiattisce."),
                LText("Residuals keep gradients healthy across dozens of layers.", "I residui proteggono il gradiente nei modelli profondi.")
            ),
            linkedLab = LabRoute.TRANSFORMERS,
            check = KnowledgeCheck(
                LText("What happens to the softmax distribution when Temperature T increases from 0.3 to 2.0?", "Cosa succede alla softmax se T passa da 0,3 a 2,0?"),
                listOf(LText("Becomes flatter / more random", "Diventa più piatta / casuale"), LText("Becomes sharper / greedy", "Diventa più netta / greedy"), LText("Stays identical", "Resta identica")),
                0,
                LText("Dividing logits by a larger T brings them closer together.", "Dividere i logit per un T grande li avvicina tra loro."),
                LText("Larger T reduces differences between logits, raising entropy.", "T maggiore riduce le differenze e aumenta l'entropia.")
            )
        )
    )
)

val moduleAdvancedPractical = CurriculumModule(
    id = "mod_advanced_ml",
    stageNumber = 10,
    title = LText("Diagnostics, PCA, RL & XAI", "Diagnostica, PCA, RL e XAI"),
    subtitle = LText("Production evaluation, reduction, agents & explainability", "Valutazione, riduzione, agenti e spiegabilità"),
    difficulty = Difficulty.ADVANCED,
    lessons = listOf(
        Lesson(
            id = "adv_eval",
            moduleId = "mod_advanced_ml",
            chapter = LText("Module 11 · Practical ML", "Modulo 11 · ML Pratico"),
            title = LText("Evaluation, Imbalance & Data Leakage", "Valutazione, Sbilanciamento e Data Leakage"),
            summary = LText(
                "Precision, Recall, F1, ROC/AUC, K-Fold cross-validation and preventing leakage.",
                "Precision, Recall, F1, ROC/AUC, K-Fold e prevenzione del data leakage."
            ),
            difficulty = Difficulty.INTERMEDIATE,
            durationMinutes = 13,
            prerequisites = listOf("algo1_linear_logistic"),
            objectives = listOf(
                LText("Spot misleading accuracy on imbalanced datasets.", "Riconoscere l'accuratezza fuorviante su dati sbilanciati."),
                LText("Fit preprocessing only inside training folds.", "Adattare il preprocessing solo sui dati di training.")
            ),
            intuition = LText(
                "If only 5% of emails are spam, a lazy model that predicts 'NOT spam' for everything scores 95% accuracy — while failing completely! Precision, Recall, F1, and ROC-AUC expose the truth.",
                "Se solo il 5% delle email è spam, un modello che dice sempre 'non spam' ottiene il 95% di accuratezza fallendo del tutto! Precision, Recall e F1 rivelano la verità."
            ),
            analogy = LText(
                "A smoke alarm that never rings is 99.9% 'accurate' across the year — and totally useless in a fire.",
                "Un allarme antincendio spento ha il 99,9% di 'accuratezza' in un anno — ma è inutile quando serve."
            ),
            formula = "F_1 = \\frac{2 \\cdot \\text{Prec} \\cdot \\text{Rec}}{\\text{Prec} + \\text{Rec}} \\qquad \\text{Recall} = \\frac{TP}{TP + FN}",
            workedSteps = listOf(
                WorkedStep("TP=0,\\; FN=5,\\; TN=95 \\implies \\text{Acc}=95\\%", LText("Looks great on paper!", "Sembra ottima sulla carta!")),
                WorkedStep("\\text{Recall} = 0/5 = 0,\\; F_1 = 0", LText("Exposes total failure on the positive class.", "Rivela il fallimento totale sulla classe positiva."))
            ),
            mlConnection = LText(
                "Proper validation splits and leak-free pipelines separate real ML engineering from lucky notebooks.",
                "Split corretti e pipeline senza leakage distinguono il vero ML engineering."
            ),
            commonMistake = LText(
                "Normalizing the whole dataset before splitting into train and test — test mean/std leaks into training!",
                "Normalizzare l'intero dataset prima dello split train/test."
            ),
            keyTakeaways = listOf(
                LText("Always inspect Precision, Recall, F1 and ROC/AUC together.", "Controlla sempre Precision, Recall, F1 e ROC/AUC."),
                LText("Fit scalers and imputers on training data only.", "Adatta scaler e imputatori solo sul training.")
            ),
            linkedLab = LabRoute.DIAGNOSTICS,
            check = KnowledgeCheck(
                LText("When must you fit a StandardScaler?", "Quando devi adattare (fit) uno StandardScaler?"),
                listOf(LText("On the training split only", "Solo sul training split"), LText("On the entire dataset before split", "Sull'intero dataset prima dello split"), LText("On the test set only", "Solo sul test set")),
                0,
                LText("Avoid leaking test statistics into training.", "Evita di far trapelare statistiche del test."),
                LText("Fit on train, then transform both train and validation/test using those train stats.", "Fit sul train, poi transform su train e validazione/test.")
            )
        ),
        Lesson(
            id = "adv_pca_rl_xai",
            moduleId = "mod_advanced_ml",
            chapter = LText("Module 11 · Practical ML", "Modulo 11 · ML Pratico"),
            title = LText("PCA, Q-Learning & Explainable AI", "PCA, Q-Learning e IA Spiegabile"),
            summary = LText(
                "Compress features with eigenvectors, train agents with rewards, and explain predictions.",
                "Comprimi dati con autovettori, allena agenti con ricompense e spiega le predizioni."
            ),
            difficulty = Difficulty.ADVANCED,
            durationMinutes = 15,
            prerequisites = listOf("la5_transforms_eigen"),
            objectives = listOf(
                LText("Read explained variance ratios in PCA.", "Leggere la varianza spiegata nella PCA."),
                LText("Apply the Bellman Q-learning update rule.", "Applicare l'aggiornamento Q-learning di Bellman.")
            ),
            intuition = LText(
                "PCA finds orthogonal axes capturing maximum variance so you can compress 4D Iris data into 2D with >95% variance kept. Q-learning learns optimal actions by balancing exploration (ε) and delayed rewards (γ). XAI tools like Shapley values split each prediction fairly among features.",
                "La PCA trova assi ortogonali che catturano la massima varianza. Q-learning apprende azioni ottimali bilanciando esplorazione (ε) e ricompense future (γ). Gli strumenti XAI come Shapley attribuiscono il contributo a ogni feature."
            ),
            analogy = LText(
                "PCA is taking the best camera angle of a 3D sculpture so its 2D photo shows the most detail.",
                "La PCA è scegliere l'angolazione migliore di una scultura 3D per mostrarne il massimo dettaglio in una foto 2D."
            ),
            formula = "Q(s,a) \\leftarrow Q(s,a) + \\alpha\\left[r + \\gamma\\max_{a'}Q(s',a') - Q(s,a)\\right]",
            workedSteps = listOf(
                WorkedStep("\\Sigma = \\frac{1}{n-1}X^TX", LText("Covariance matrix captures pairwise spread.", "La matrice di covarianza misura la dispersione.")),
                WorkedStep("r + \\gamma \\max_{a'} Q(s',a')", LText("TD target blends immediate reward with discounted future.", "Target TD: ricompensa immediata + futuro scontato."))
            ),
            mlConnection = LText(
                "These three pillars cover dimensionality reduction, sequential decision making, and trustworthy model inspection.",
                "Questi tre pilastri coprono riduzione dimensionale, decisioni sequenziali e interpretabilità."
            ),
            commonMistake = LText(
                "Forgetting to standardize features before PCA when units differ wildly (e.g., salary vs age).",
                "Dimenticare di standardizzare le feature prima della PCA quando le scale sono diverse."
            ),
            keyTakeaways = listOf(
                LText("Standardize before PCA when features have different units.", "Standardizza prima della PCA se le unità differiscono."),
                LText("Exploration (ε) helps Q-learning discover better long-term paths.", "L'esplorazione (ε) aiuta Q-learning a scoprire percorsi migliori.")
            ),
            linkedLab = LabRoute.PCA_DIM,
            check = KnowledgeCheck(
                LText("In Q-learning, what does the discount factor γ close to 1 mean?", "In Q-learning, cosa indica un fattore di sconto γ vicino a 1?"),
                listOf(LText("Agent values long-term future rewards", "L'agente valorizza le ricompense future"), LText("Agent only cares about the next step", "L'agente guarda solo il passo immediato"), LText("Learning stops immediately", "L'apprendimento si ferma")),
                0,
                LText("Compare γ=0.1 vs γ=0.95 inside the Bellman update.", "Confronta γ=0,1 vs γ=0,95 nell'equazione di Bellman."),
                LText("γ near 1 makes future rewards strongly influence current action values.", "γ vicino a 1 dà grande peso alle ricompense future.")
            )
        )
    )
)
