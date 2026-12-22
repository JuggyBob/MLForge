package com.example.core.data

import com.example.core.localization.LText

val extraNeuralLessons: List<Lesson> = listOf(
    Lesson(
        id = "nn3_mlp_universal",
        moduleId = "mod_neural_nets",
        chapter = LText("Chapters H–I · Deep Architectures", "Capitoli H–I · Architetture Profonde"),
        title = LText("Multi-Layer Perceptrons & Universal Approximation", "MLP e Approssimazione Universale"),
        summary = LText(
            "See how stacking ReLU layers folds space cleanly into arbitrary non-linear boundaries.",
            "Osserva come impilare strati ReLU piega lo spazio per approssimare qualsiasi funzione continua."
        ),
        difficulty = Difficulty.INTERMEDIATE,
        durationMinutes = 8,
        prerequisites = listOf("nn1_neurons_activations"),
        objectives = listOf(
            LText("Understand how hidden neurons partition input space with hyperplanes.", "Capire come i neuroni nascosti dividono lo spazio con iperpiani."),
            LText("Contrast width vs depth efficiency in MLPs.", "Confrontare larghezza vs profondità negli MLP.")
        ),
        intuition = LText(
            "Each hidden ReLU neuron places a straight crease line across space: flat zero on one side, tilted ramp on the other. Combining just a few creases lets a 2-layer MLP carve triangles, circles, and XOR islands — and deeper layers reuse earlier edges exponentially efficiently!",
            "Ogni neurone ReLU piega lo spazio lungo una retta. Combinando più neuroni in strati nascosti, un MLP può costruire forme chiuse come cerchi, spirali e XOR!"
        ),
        analogy = LText(
            "Origami: one simple fold splits paper in two; composing several folds in sequence creates intricate 3D shapes.",
            "Origami: una singola piega è semplice, ma impilare più pieghe in sequenza crea forme complesse."
        ),
        formula = "\\hat{y} = W_2\\,\\text{ReLU}(W_1 \\mathbf{x} + \\mathbf{b}_1) + \\mathbf{b}_2",
        symbols = listOf(
            SymbolMeaning("W_1, W_2", LText("Hidden and output weight matrices.", "Matrici dei pesi nascosti e di uscita."))
        ),
        workedExampleTitle = LText("Parameter count of 784 → 128 → 10 MLP", "Conteggio parametri MLP 784 → 128 → 10"),
        workedSteps = listOf(
            WorkedStep("Layer 1: 784×128 + 128 biases = 100,480", LText("Weights plus one bias per hidden unit.", "Pesi più 128 bias.")),
            WorkedStep("Layer 2: 128×10 + 10 biases = 1,290 → Total 101,770", LText("Every dense layer multiplies adjacent sizes.", "Ogni strato denso collega tutti gli input alle uscite."))
        ),
        mlConnection = LText(
            "MLPs serve as the Feed-Forward (FFN) block inside EVERY Transformer layer, storing vast factual associations!",
            "Gli MLP formano il blocco FFN dentro OGNI strato di ogni Transformer moderno!"
        ),
        commonMistake = LText(
            "Forgetting bias terms when counting parameters, or making an MLP 100× wider instead of using 2–4 clean hidden layers.",
            "Dimenticare i bias nel conteggio dei parametri o ignorare i vantaggi della profondità."
        ),
        keyTakeaways = listOf(
            LText("Hidden layers compose simple linear cuts into rich curves.", "Gli strati nascosti combinano tagli lineari in confini complessi.")
        ),
        linkedLab = LabRoute.NEURAL_NET
    ),
    Lesson(
        id = "nn4_init_vanishing",
        moduleId = "mod_neural_nets",
        chapter = LText("Chapters H–I · Deep Architectures", "Capitolo H · Stabilità Profonda"),
        title = LText("Xavier / He Init & Vanishing Gradients", "Inizializzazione Xavier / He e Vanishing Gradient"),
        summary = LText(
            "Keep signal variance near 1.0 across deep layers so early weights don't freeze or explode.",
            "Mantieni stabile la varianza del segnale nei modelli profondi evitando gradienti nulli o esplosivi."
        ),
        difficulty = Difficulty.ADVANCED,
        durationMinutes = 9,
        prerequisites = listOf("nn2_backprop", "c4_exp_log_deriv"),
        objectives = listOf(
            LText("Compute He variance scale √(2 / n_in) for ReLU vs Xavier √(1 / n_in).", "Calcolare le scale He √(2 / n_in) e Xavier √(1 / n_in)."),
            LText("Explain why multiplying 20 numbers < 0.5 vanishes to ~0.000001.", "Spiegare perché moltiplicare 20 fattori < 0,5 annulla il gradiente.")
        ),
        intuition = LText(
            "If you start every weight too small (0.01), signals shrink 10× per layer until layer 10 receives pure zero! Start weights too big (2.0), and activations explode to NaN! Scaling initial weights by 1/√n_in (Xavier for Tanh) or √(2/n_in) (He for ReLU, which zeroes half the inputs!) preserves exact signal strength!",
            "Pesi troppo piccoli fanno spegnere segnale e gradienti dopo pochi strati; troppo grandi fanno esplodere a NaN! La scala Xavier (1/√n) e He (√(2/n) per ReLU che azzera metà neuroni) mantengono varianza costante!"
        ),
        analogy = LText(
            "Telephone game across 20 people: whispering slightly quieter each turn loses the message by person #10; shouting distorts into noise.",
            "Telefono senza fili tra 20 persone: sussurrare troppo fa sparire il segnale, urlare lo fa saturare."
        ),
        formula = "\\text{Var}(w) = \\frac{1}{n_{\\text{in}}}\\;(\\text{Xavier}),\\qquad \\text{Var}(w) = \\frac{2}{n_{\\text{in}}}\\;(\\text{He for ReLU})",
        symbols = listOf(
            SymbolMeaning("n_{\\text{in}}", LText("Fan-in: number of inputs feeding the neuron.", "Numero di ingressi che entrano nel neurone."))
        ),
        workedExampleTitle = LText("ReLU layer with 512 inputs", "Strato ReLU con 512 ingressi"),
        workedSteps = listOf(
            WorkedStep("std = √(2 / 512) = √(1 / 256) = 1/16 = 0.0625", LText("Weights start around ±0.0625 instead of ±1.0!", "Pesi iniziali intorno a ±0,0625 anziché ±1,0!"))
        ),
        mlConnection = LText(
            "Never initialize all neural weights to 0 — every neuron in the layer would compute identical gradients forever (symmetry trap)!",
            "Non inizializzare MAI tutti i pesi a zero: tutti i neuroni resterebbero identici per sempre!"
        ),
        commonMistake = LText(
            "Zero-initializing weights or drawing from N(0, 1) regardless of layer width.",
            "Inizializzare tutti i pesi a zero o usare varianza 1 indipendentemente dalla larghezza."
        ),
        keyTakeaways = listOf(
            LText("Break symmetry with random weights; match variance via He/Xavier!", "Rompi la simmetria con pesi casuali scalati tramite He o Xavier.")
        ),
        linkedLab = LabRoute.NEURAL_NET
    ),
    Lesson(
        id = "nn5_batchnorm_drop",
        moduleId = "mod_neural_nets",
        chapter = LText("Chapters H–I · Deep Architectures", "Capitolo I · Regolarizzazione Profonda"),
        title = LText("BatchNorm, LayerNorm & Dropout", "BatchNorm, LayerNorm e Dropout"),
        summary = LText(
            "Re-center activations inside every block and prevent neuron co-adaptation with Dropout.",
            "Ri-centra le attivazioni tra gli strati e previeni la co-dipendenza dei neuroni con il Dropout."
        ),
        difficulty = Difficulty.INTERMEDIATE,
        durationMinutes = 8,
        prerequisites = listOf("nn4_init_vanishing", "mld_regularization"),
        objectives = listOf(
            LText("Contrast BatchNorm (across batch) vs LayerNorm (per sample, used in LLMs).", "Confrontare BatchNorm (sul batch) vs LayerNorm (per esempio, usato negli LLM)."),
            LText("Understand inverted Dropout scaling between train() and eval() modes.", "Capire lo scaling del Dropout tra modalità train() ed eval().")
        ),
        intuition = LText(
            "BatchNorm stabilizes each feature across the current mini-batch; LayerNorm normalizes all features inside EACH single token independently (crucial when sequence batches vary or have size 1!). Meanwhile, Dropout randomly switches off p% of neurons during training so the network spreads knowledge redundantly like a resilient team.",
            "BatchNorm normalizza lungo il batch; LayerNorm normalizza tutte le feature di ogni singolo token indipendentemente (fondamentale nei Transformer!). Il Dropout spegne casualmente una frazione p di neuroni in training per evitare dipendenze fragili."
        ),
        analogy = LText(
            "Dropout is like training a basketball team while randomly benching 2 players every drill — no single star carries everything, and at game time (eval) all players play together!",
            "Allenare una squadra lasciando fuori giocatori a caso: in partita (eval) giocano tutti e il team è più solido!"
        ),
        formula = "\\hat{x} = \\gamma \\frac{x - \\mu}{\\sqrt{\\sigma^2 + \\epsilon}} + \\beta",
        symbols = listOf(
            SymbolMeaning("\\gamma, \\beta", LText("Learnable scale & shift parameters.", "Parametri apprendibili di scala e spostamento."))
        ),
        workedExampleTitle = LText("Train vs Eval behavior pitfall", "Differenza tra train() ed eval()"),
        workedSteps = listOf(
            WorkedStep("Training with Dropout p=0.5 scales surviving units × 1/(1-0.5) = 2×", LText("Keeps expected sum identical during training!", "Mantiene costante la media attesa!")),
            WorkedStep("At inference eval(): turn Dropout OFF and use BatchNorm running stats!", LText("Deterministic, clean predictions!", "Predizioni deterministiche e stabili!"))
        ),
        mlConnection = LText(
            "LLMs use RMSNorm (simplified LayerNorm without mean subtraction) before attention and FFN blocks; Vision CNNs favor BatchNorm.",
            "Gli LLM moderni usano RMSNorm/LayerNorm prima di attention e FFN; le CNN usano spesso BatchNorm."
        ),
        commonMistake = LText(
            "Forgetting model.eval() during testing — leaving Dropout ON causes random noisy test predictions!",
            "Dimenticare eval() in fase di test lasciando attivo il Dropout!"
        ),
        keyTakeaways = listOf(
            LText("LayerNorm works per sample; Dropout switches off during eval().", "LayerNorm agisce per campione; il Dropout si disattiva in eval().")
        ),
        linkedLab = LabRoute.NEURAL_NET
    ),
    Lesson(
        id = "nn6_residual_skip",
        moduleId = "mod_neural_nets",
        chapter = LText("Chapters H–I · Deep Architectures", "Capitolo I · Connessioni Residue"),
        title = LText("Skip Connections & Deep ResNets", "Connessioni Residue (Skip) e ResNet"),
        summary = LText(
            "How adding y = F(x) + x created a gradient superhighway unlocking 100+ layer networks.",
            "Come sommare y = F(x) + x ha creato un'autostrada per i gradienti sbloccando reti a 100+ strati."
        ),
        difficulty = Difficulty.INTERMEDIATE,
        durationMinutes = 8,
        prerequisites = listOf("nn4_init_vanishing"),
        objectives = listOf(
            LText("Differentiate y = F(x) + x to see why gradients flow cleanly via '+ 1'.", "Derivare y = F(x) + x per vedere il flusso diretto '+ 1' del gradiente."),
            LText("Understand why learning a small residual change F(x) beats rebuilding x from scratch.", "Capire perché imparare una correzione residua F(x) è più facile da apprendere.")
        ),
        intuition = LText(
            "Before ResNets, making a network 50 layers deep actually HURT accuracy because signals degraded across 50 transforms. Adding an identity shortcut y = F(x) + x lets a layer simply learn a gentle refinement F(x) on top of x — and during backprop, ∂(F(x)+x)/∂x = F'(x) + 1 guarantees a direct unblocked gradient superhighway straight back to layer 1!",
            "Sommare la scorciatoia y = F(x) + x permette allo strato di imparare solo un piccolo raffinamento rispetto all'input. In backpropagation, ∂(F(x)+x)/∂x = F'(x) + 1 apre un'autostrada diretta per il gradiente!"
        ),
        analogy = LText(
            "Editing a draft essay with tracked changes (+ refinement) instead of rewriting the whole book blindly from memory every chapter.",
            "Modificare un testo esistente aggiungendo correzioni anziché riscriverlo tutto da zero ad ogni passo."
        ),
        formula = "\\mathbf{y} = F(\\mathbf{x}) + \\mathbf{x} \\qquad \\frac{\\partial L}{\\partial \\mathbf{x}} = \\frac{\\partial L}{\\partial \\mathbf{y}}\\left(1 + \\frac{\\partial F}{\\partial \\mathbf{x}}\\right)",
        symbols = listOf(
            SymbolMeaning("+\\mathbf{x}", LText("Identity skip shortcut passing x directly.", "Scorciatoia identità che trasmette x direttamente."))
        ),
        workedExampleTitle = LText("Shape alignment in residual addition", "Coerenza delle shape nella somma residua"),
        workedSteps = listOf(
            WorkedStep("If x has shape (B, C) and F(x) has shape (B, C), F(x) + x adds directly", LText("Exact same dimensions required for +.", "Servono dimensioni compatibili per la somma.")),
            WorkedStep("If dimensions change, project x with a 1×1 linear/conv shortcut", LText("Keeps shortcut smooth when downsampling.", "Una proiezione 1×1 adatta eventuali cambi di dimensione."))
        ),
        mlConnection = LText(
            "Every CNN backbone (ResNet, ConvNeXt) AND every Transformer block relies on x = x + Attn(Norm(x)) residual streams!",
            "Sia le ResNet sia OGNI blocco dei Transformer moderni usano il flusso residuo x + Attn(Norm(x))!"
        ),
        commonMistake = LText(
            "Placing ReLU BEFORE checking if residual additions preserve negative refinements.",
            "Confondere l'ordine Pre-Norm x + F(Norm(x)) vs Post-Norm — oggi nei Transformer domina Pre-Norm per stabilità."
        ),
        keyTakeaways = listOf(
            LText("Residual skips add +1 to the gradient path, curing vanishing depth.", "Le skip connection aggiungono +1 al percorso del gradiente.")
        ),
        linkedLab = LabRoute.CNN
    )
)

val extraModernAILessons: List<Lesson> = listOf(
    Lesson(
        id = "ai_rnn_lstm",
        moduleId = "mod_transformers",
        chapter = LText("Module 10 · Sequence Evolution", "Modulo 10 · Dai Sequenziali ai Transformer"),
        title = LText("RNNs, LSTMs & Why Attention Won", "RNN, LSTM e Perché Ha Vinto l'Attenzione"),
        summary = LText(
            "How recurrent loops carried hidden memory h_t step-by-step — and why parallel Transformers replaced them.",
            "Come le reti ricorrenti mantenevano una memoria h_t passo per passo — e perché i Transformer le hanno superate."
        ),
        difficulty = Difficulty.INTERMEDIATE,
        durationMinutes = 9,
        prerequisites = listOf("nn2_backprop"),
        objectives = listOf(
            LText("Trace recurrent state h_t = tanh(W_h h_{t-1} + W_x x_t).", "Seguire lo stato ricorrente h_t = tanh(W_h h_{t-1} + W_x x_t)."),
            LText("Compare sequential O(T) recurrence vs parallel O(1) self-attention.", "Confrontare ricorrenza sequenziale vs self-attention parallela.")
        ),
        intuition = LText(
            "An RNN reads one word at a time, updating a fixed summary notebook h_t. Over 100 words, early facts fade (information bottleneck & vanishing BPTT gradients!). LSTMs added forget/input/output gates to protect memory, yet still processed sequentially word-by-word — whereas Transformers inspect ALL words in parallel and connect distant words in 1 hop!",
            "Una RNN legge una parola alla volta aggiornando uno stato h_t (collo di bottiglia e addestramento lento sequenziale). Le LSTM proteggono la memoria con dei gate, ma i Transformer elaborano tutti i token in parallelo con connessioni dirette a distanza arbitraria!"
        ),
        analogy = LText(
            "Reading a novel through a tiny keyhole memory note (RNN) vs laying two whole pages side-by-side on your desk (Self-Attention).",
            "Leggere parola per parola con un appunto minuscolo (RNN) contro guardare l'intera pagina insieme (Self-Attention)."
        ),
        formula = "\\mathbf{h}_t = \\tanh(W_h \\mathbf{h}_{t-1} + W_x \\mathbf{x}_t + \\mathbf{b})",
        symbols = listOf(
            SymbolMeaning("\\mathbf{h}_t", LText("Hidden summary vector carried from step t-1.", "Stato nascosto trasportato dal passo precedente."))
        ),
        workedExampleTitle = LText("Path length between word 1 and word 500", "Distanza di comunicazione tra parola 1 e parola 500"),
        workedSteps = listOf(
            WorkedStep("RNN/LSTM: 499 sequential multiplications!", LText("Slow on GPUs; early signals fade.", "Lento su GPU; il segnale sbiadisce.")),
            WorkedStep("Self-Attention: 1 direct Q·Kᵀ dot product!", LText("Direct 1-step shortcut regardless of sequence distance.", "Collegamento diretto in 1 solo passo!"))
        ),
        mlConnection = LText(
            "Understanding RNN memory bottlenecks clarifies why Transformer scaling unlocked GPT/Gemini.",
            "Capire il collo di bottiglia delle RNN spiega perché i Transformer hanno scalato gli LLM."
        ),
        commonMistake = LText(
            "Assuming Transformers cost less memory on giant context windows — attention scales O(T²) in length T while RNN/SSM inference stays O(1) per step!",
            "Dimenticare che la self-attention cresce come O(T²) sulla lunghezza T!"
        ),
        keyTakeaways = listOf(
            LText("RNN = O(1) state, sequential; Attention = full parallel, O(T²) pairwise.", "RNN = stato compatto ma sequenziale; Attention = parallela ma O(T²).")
        ),
        linkedLab = LabRoute.TRANSFORMERS
    ),
    Lesson(
        id = "ai_multihead_cross",
        moduleId = "mod_transformers",
        chapter = LText("Module 10 · Transformers", "Modulo 10 · Transformer"),
        title = LText("Multi-Head, Cross-Attention & KV Cache", "Multi-Head, Cross-Attention e KV Cache"),
        summary = LText(
            "Run multiple parallel attention specialists and reuse past Keys/Values for fast token generation.",
            "Esegui più teste di attenzione in parallelo e riutilizza Key/Value con la KV Cache."
        ),
        difficulty = Difficulty.ADVANCED,
        durationMinutes = 9,
        prerequisites = listOf("tr_attention", "mld_attention_qkv"),
        objectives = listOf(
            LText("Split d_model into h parallel heads of dimension d_k = d_model / h.", "Dividere d_model in h teste di dimensione d_k = d_model / h."),
            LText("Understand how KV caching prevents recomputing previous tokens during decoding.", "Capire come la KV Cache evita di ricalcolare i token passati.")
        ),
        intuition = LText(
            "One single attention map averages all relationships together. Splitting d_model = 512 into 8 heads of 64 dims lets Head 1 track verbs, Head 2 track pronouns, Head 3 track code brackets — at the SAME compute cost! During chat generation, caching K and V vectors of prior tokens avoids recomputing the entire conversation every word!",
            "Dividere 512 dimensioni in 8 teste da 64 permette a ciascuna testa di seguire aspetti diversi (verbi, pronomi, parentesi) allo stesso costo computazionale! La KV Cache salva K e V dei token già generati per velocizzare l'inferenza."
        ),
        analogy = LText(
            "Instead of re-reading chapters 1–10 every time you write one new sentence, keep sticky-note summaries (K, V cache) open on your desk!",
            "Invece di rileggere da zero l'intero libro a ogni parola nuova, tieni pronti i riassunti Key/Value già calcolati!"
        ),
        formula = "\\text{MHA}(Q,K,V) = \\text{Concat}(\\text{head}_1,\\dots,\\text{head}_h)\\,W^O",
        symbols = listOf(
            SymbolMeaning("h", LText("Number of parallel attention heads.", "Numero di teste di attenzione parallele."))
        ),
        workedExampleTitle = LText("Head dimensions for d_model = 768, h = 12", "Dimensioni per d_model = 768, h = 12"),
        workedSteps = listOf(
            WorkedStep("d_k = 768 / 12 = 64 per head", LText("Concatenating 12×64 restores 768 cleanly!", "Concatenare 12×64 ricostruisce 768!"))
        ),
        mlConnection = LText(
            "Grouped-Query Attention (GQA) shares fewer K/V heads across Query heads specifically to shrink KV cache RAM!",
            "La Grouped-Query Attention (GQA) condivide K e V per ridurre proprio la memoria della KV Cache!"
        ),
        commonMistake = LText(
            "Thinking 8 heads costs 8× more compute than 1 full-dim head — because each head shrinks by 1/8, total compute stays essentially equal!",
            "Credere che 8 teste costino 8× in più: ciascuna usa 1/8 delle dimensioni!"
        ),
        keyTakeaways = listOf(
            LText("Multi-head = specialized subspaces; KV Cache = fast O(T) generation per token.", "Multi-head = sottospazi specializzati; KV Cache = generazione rapida.")
        ),
        linkedLab = LabRoute.TRANSFORMERS
    ),
    Lesson(
        id = "ai_pretrain_rlhf",
        moduleId = "mod_transformers",
        chapter = LText("Module 10 · LLM Training Pipeline", "Modulo 10 · Addestramento LLM"),
        title = LText("Pretraining, SFT & Preference Alignment", "Pretraining, SFT e Allineamento (RLHF/DPO)"),
        summary = LText(
            "From raw next-token prediction over trillions of words to helpful, instruction-following models.",
            "Dalla predizione del prossimo token su enormi testi al modello istruito e allineato alle preferenze."
        ),
        difficulty = Difficulty.ADVANCED,
        durationMinutes = 9,
        prerequisites = listOf("tr_decoding", "adv_pca_rl_xai"),
        objectives = listOf(
            LText("Trace the 3-stage LLM recipe: Pretraining → SFT → RLHF/DPO.", "Seguire le 3 fasi: Pretraining → SFT → RLHF/DPO."),
            LText("Know why base next-token models complete prompts rather than answering politely.", "Capire perché un modello base completa il testo anziché rispondere alle istruzioni.")
        ),
        intuition = LText(
            "Stage 1 (Pretraining) learns world knowledge & grammar by predicting the next token across vast text — yielding a 'text completer' (ask a question and it might just append more questions!). Stage 2 (SFT) fine-tunes on high-quality (instruction, helpful answer) dialogues. Stage 3 (RLHF / DPO) rewards clear, honest, preferred answers while staying close via KL regularization.",
            "1) Pretraining: predice il prossimo token (impara conoscenze ma completa solo il testo). 2) SFT: esempi di dialoghi domanda/risposta. 3) RLHF/DPO: premia le risposte preferite dagli utenti limitando la deriva con la KL."
        ),
        analogy = LText(
            "Reading an entire library (Pretraining), apprenticing with answer templates (SFT), then receiving feedback coaching from mentors (RLHF/DPO).",
            "Leggere tutta la biblioteca (Pretraining), imparare il formato guida (SFT), poi affinare con feedback umano (RLHF/DPO)."
        ),
        formula = "\\mathcal{L}_{\\text{align}} = -\\mathbb{E}[r(x, y)] + \\beta \\, D_{\\text{KL}}(\\pi_\\theta \\parallel \\pi_{\\text{ref}})",
        symbols = listOf(
            SymbolMeaning("\\beta\\,D_{\\text{KL}}", LText("Prevents model from gaming reward into nonsense.", "Evita che il modello degeneri per massimizzare il reward."))
        ),
        workedExampleTitle = LText("Base model vs Chat-tuned behavior", "Comportamento base vs Chat-tuned"),
        workedSteps = listOf(
            WorkedStep("Prompt: 'Explain dot product' → Base might append '1. What is a norm?'", LText("Base predicts likely web text continuation.", "Il modello base continua come una pagina web.")),
            WorkedStep("SFT + Alignment → immediately answers cleanly step-by-step!", LText("Follows assistant format & clarity goals.", "Risponde subito in modo utile e chiaro."))
        ),
        mlConnection = LText(
            "LoRA and DPO allow small teams to adapt open weights efficiently on single GPUs.",
            "LoRA e DPO permettono di allineare modelli aperti anche con poche risorse GPU."
        ),
        commonMistake = LText(
            "Thinking post-training injects huge new knowledge — most factual knowledge enters during Pretraining; SFT/RLHF mostly shape style, format, and reasoning.",
            "Credere che SFT insegni tutta la conoscenza fattuale: la conoscenza nasce soprattutto nel Pretraining!"
        ),
        keyTakeaways = listOf(
            LText("Pretraining builds capability; SFT & RLHF/DPO align behavior.", "Il Pretraining crea le basi; SFT e RLHF/DPO allineano il comportamento.")
        ),
        linkedLab = LabRoute.TRANSFORMERS
    ),
    Lesson(
        id = "ai_rag_agents",
        moduleId = "mod_transformers",
        chapter = LText("Module 10 · Applied Modern AI", "Modulo 10 · IA Moderna Applicata"),
        title = LText("Semantic Search, RAG & Model Evals", "Ricerca Semantica, RAG e Valutazione"),
        summary = LText(
            "Ground LLM answers in fresh external documents using vector embeddings and prevent silent hallucinations.",
            "Ancora le risposte degli LLM ai documenti reali tramite embedding vettoriali e verifica l'affidabilità."
        ),
        difficulty = Difficulty.INTERMEDIATE,
        durationMinutes = 8,
        prerequisites = listOf("lad_cosine_sim", "ai_pretrain_rlhf"),
        objectives = listOf(
            LText("Trace Chunk → Embed → Retrieve Top-K → Grounded Answer (RAG).", "Seguire il flusso Chunk → Embedding → Top-K → Risposta RAG."),
            LText("Evaluate retrieval (Recall@K) separately from generation faithfulness.", "Valutare separatamente il recupero (Recall@K) e la fedeltà della risposta.")
        ),
        intuition = LText(
            "Instead of forcing an LLM to memorize your private PDFs inside weights, split documents into clean chunks, convert each chunk to an embedding vector, and at query time retrieve the top-K chunks closest in cosine similarity — pasting them directly into the prompt so the model cites verified facts!",
            "RAG divide i documenti in blocchi (chunk), li trasforma in vettori embedding e recupera i Top-K più vicini per similarità coseno da inserire nel prompt come fonte verificata!"
        ),
        analogy = LText(
            "Giving a student an open-book exam where they instantly flip to the 3 relevant pages before writing their answer.",
            "Un esame a libro aperto: trovi prima le 3 pagine giuste, poi formuli la risposta."
        ),
        formula = "\\text{Top-}K(q) = \\arg\\max_{|S|=K} \\sum_{d\\in S} \\frac{e(q)\\cdot e(d)}{\\|e(q)\\|\\,\\|e(d)\\|}",
        symbols = listOf(
            SymbolMeaning("e(q), e(d)", LText("Dense embedding vectors for query and chunk.", "Vettori embedding di domanda e documento."))
        ),
        workedExampleTitle = LText("Debugging a wrong RAG answer", "Debug di una risposta RAG errata"),
        workedSteps = listOf(
            WorkedStep("Step 1: Check if the right chunk was retrieved in Top-K!", LText("If retrieval missed it, fixing the prompt won't help.", "Se il recupero fallisce, cambiare prompt non basta.")),
            WorkedStep("Step 2: Check chunk size & overlap + reranker.", LText("Balanced chunks (~300–500 tokens) keep context intact.", "Chunk bilanciati mantengono il contesto integro."))
        ),
        mlConnection = LText(
            "ML Forge's own context grounding works by injecting ONLY your active lesson and explicit lab measurements directly into the tutor prompt!",
            "Anche il Tutor di ML Forge usa contesto ancorato iniettando la tua lezione attiva e i parametri del laboratorio!"
        ),
        commonMistake = LText(
            "Blaming the LLM for hallucinating when the vector search retrieved completely irrelevant chunks!",
            "Incolpare l'LLM quando la ricerca semantica non ha recuperato il chunk giusto!"
        ),
        keyTakeaways = listOf(
            LText("RAG = Retrieve verified context via embeddings → Generate grounded output.", "RAG = Recupera contesto verificato con embedding → Genera risposta ancorata.")
        ),
        linkedLab = LabRoute.EMBEDDINGS
    )
)

val pythonNumpyModule = CurriculumModule(
    id = "mod_python_numpy",
    stageNumber = 14,
    title = LText("Python & NumPy Scientific Computing", "Python e Calcolo Scientifico NumPy"),
    subtitle = LText(
        "Lists, functions, multidimensional arrays, slicing, @ matrix ops & leak-free data prep",
        "Liste, funzioni, array multidimensionali, slicing, prodotto @ e preparazione dati"
    ),
    difficulty = Difficulty.BEGINNER,
    lessons = listOf(
        Lesson(
            id = "py1_lists_funcs",
            moduleId = "mod_python_numpy",
            chapter = LText("Python Essentials", "Basi Python"),
            title = LText("Python Lists, Slicing & Math Functions", "Liste Python, Slicing e Funzioni"),
            summary = LText(
                "Master 0-based indexing, negative indices, slices [start:stop], and clean Python functions.",
                "Padroneggia indici da 0, indici negativi, slicing [start:stop] e funzioni Python."
            ),
            difficulty = Difficulty.BEGINNER,
            durationMinutes = 7,
            prerequisites = listOf("f1_functions"),
            objectives = listOf(
                LText("Read Python slicing a[1:4] (start inclusive, stop exclusive!).", "Leggere lo slicing a[1:4] (inizio incluso, fine esclusa!)."),
                LText("Contrast Python list concatenation vs math arrays.", "Distinguere concatenazione di liste da somma matematica.")
            ),
            intuition = LText(
                "Python starts counting positions at 0, lets -1 grab the last element effortlessly, and slices a[start:stop] up to (but NOT including) stop — so len(a[1:4]) is simply 4 - 1 = 3 elements!",
                "Python conta da 0, usa -1 per l'ultimo elemento e nello slicing a[start:stop] esclude l'indice finale: così a[1:4] contiene esattamente 4 - 1 = 3 elementi!"
            ),
            analogy = LText(
                "Slices act like fence posts between elements: cut from post 1 to post 4 encloses 3 panels [1, 2, 3].",
                "Gli indici di taglio sono come paletti tra gli elementi: da 1 a 4 racchiude 3 caselle."
            ),
            formula = "\\text{len}(a[i:j]) = j - i \\qquad a[-1] = \\text{last item}",
            workedExampleTitle = LText("Trace slicing & list comprehension", "Analizza slicing e list comprehension"),
            workedSteps = listOf(
                WorkedStep("xs = [10, 20, 30, 40, 50]", LText("xs[1:4] → [20, 30, 40], xs[-2:] → [40, 50].", "xs[1:4] → [20, 30, 40].")),
                WorkedStep("[x**2 for x in xs[:3]] → [100, 400, 900]", LText("Compact Pythonic square mapping.", "List comprehension compatta."))
            ),
            numpy = NumPySnippet(
                "xs = [10, 20, 30, 40, 50]\ndef mse(y_true, y_pred):\n    errs = [(a - b)**2 for a, b in zip(y_true, y_pred)]\n    return sum(errs) / len(errs)",
                LText("zip() pairs matching targets and predictions cleanly!", "zip() abbina target e previsioni in modo pulito!")
            ),
            mlConnection = LText(
                "Every dataset row slice, train/test split [:cut] / [cut:], and metric helper in Python uses slicing.",
                "Ogni split train/test [:cut] e manipolazione dati in Python usa lo slicing."
            ),
            commonMistake = LText(
                "Expecting [1, 2] + [3, 4] on plain Python lists to add element-by-element — it returns [1, 2, 3, 4]!",
                "Aspettarsi che [1, 2] + [3, 4] su liste Python faccia [4, 6]: le liste si concatenano in [1, 2, 3, 4]!"
            ),
            keyTakeaways = listOf(
                LText("0-based indexing; end index of slice [i:j] is excluded.", "Indicizzazione da 0; l'estremo destro dello slicing è escluso.")
            )
        ),
        Lesson(
            id = "py2_numpy_arrays",
            moduleId = "mod_python_numpy",
            chapter = LText("NumPy Arrays", "Array NumPy"),
            title = LText("ndarrays, Shapes, Axes & Reshaping", "ndarray, Shape, Assi e Reshape"),
            summary = LText(
                "Work fluidly with 2D tables and 3D tensors, axis=0 vs axis=1 reductions, and reshape(-1, 1).",
                "Lavora con array 2D/3D, riduzioni lungo axis=0 vs axis=1 e reshape(-1, 1)."
            ),
            difficulty = Difficulty.BEGINNER,
            durationMinutes = 8,
            prerequisites = listOf("py1_lists_funcs", "lad_scalars_tensors"),
            objectives = listOf(
                LText("Distinguish axis=0 (down rows / column stats) from axis=1 (across cols / row stats).", "Distinguere axis=0 (lungo righe) da axis=1 (lungo colonne)."),
                LText("Use -1 wildcard in .reshape() cleanly.", "Usare -1 in .reshape() per inferire una dimensione.")
            ),
            intuition = LText(
                "Think of axis as the direction that GETS COLLAPSED! For a (100, 4) table of 100 students and 4 exams, .mean(axis=0) collapses the 100 students down into 4 exam averages (shape (4,)). .mean(axis=1) collapses the 4 exams down into 100 student averages!",
                "Ricorda che axis indica la dimensione che VIENE COMPRESSA! Su (100, 4), .mean(axis=0) collassa le 100 righe lasciando 4 medie di colonna; .mean(axis=1) lascia 100 medie di riga!"
            ),
            analogy = LText(
                "axis=0 squashes vertically like a heavy press top-to-bottom; axis=1 squashes horizontally left-to-right.",
                "axis=0 schiaccia in verticale (sulle righe); axis=1 schiaccia in orizzontale (sulle colonne)."
            ),
            formula = "\\text{shape } (m, n) \\xrightarrow{\\text{axis}=0} (n,),\\qquad \\xrightarrow{\\text{axis}=1} (m,)",
            workedExampleTitle = LText("Reshape a 1D feature vector for scikit-learn", "Reshape di un vettore per scikit-learn"),
            workedSteps = listOf(
                WorkedStep("x = np.arange(6)  # shape (6,)", LText("1D vector of 6 numbers.", "Vettore 1D di 6 numeri.")),
                WorkedStep("x.reshape(-1, 1) → shape (6, 1)", LText("6 samples, 1 feature each — -1 auto-fills 6!", "-1 calcola automaticamente 6 righe!"))
            ),
            numpy = NumPySnippet(
                "import numpy as np\nM = np.arange(1, 7).reshape(2, 3)  # [[1,2,3],[4,5,6]]\nprint(M.sum(axis=0))  # [5 7 9]\nprint(M.sum(axis=1))  # [6 15]",
                LText("Remember: sum(axis=0) sums DOWN each column!", "sum(axis=0) somma dall'alto in basso su ogni colonna!")
            ),
            mlConnection = LText(
                "Correct axis usage prevents subtle bugs in Softmax (must normalize along axis=-1!), standardization (axis=0), and batch losses!",
                "L'uso corretto di axis evita errori gravi su Softmax (axis=-1) e standardizzazione (axis=0)!"
            ),
            commonMistake = LText(
                "Mixing up axis=0 and axis=1 — verify shape right after reducing!",
                "Confondere axis=0 e axis=1: controlla sempre .shape subito dopo!"
            ),
            keyTakeaways = listOf(
                LText("axis=k collapses dimension k; shape=-1 auto-computes remainder.", "axis=k comprime la dimensione k; -1 deduce la misura mancante.")
            ),
            linkedLab = LabRoute.DATASETS
        ),
        Lesson(
            id = "py3_numpy_linalg",
            moduleId = "mod_python_numpy",
            chapter = LText("NumPy Scientific Math", "Calcolo NumPy"),
            title = LText("Linear Algebra & Vectorized Masks in NumPy", "Algebra Lineare e Maschere in NumPy"),
            summary = LText(
                "Master @ matrix products, np.where, boolean masking, and np.linalg solvers in crisp idiomatic code.",
                "Padroneggia @, np.where, maschere booleane e np.linalg in codice pulito."
            ),
            difficulty = Difficulty.INTERMEDIATE,
            durationMinutes = 8,
            prerequisites = listOf("py2_numpy_arrays", "mld_numpy_vec"),
            objectives = listOf(
                LText("Filter rows cleanly with boolean masks X[y == 1].", "Filtrare righe con maschere booleane X[y == 1]."),
                LText("Implement ReLU and solves cleanly via np.maximum and np.linalg.", "Scrivere ReLU e risolutori con np.maximum e np.linalg.")
            ),
            intuition = LText(
                "Comparing an array (y == 1) produces a True/False mask array, which instantly filters matching rows without loops! Combined with np.where, np.maximum, and np.linalg.solve / norm / eig, 5 lines of NumPy express entire ML algorithms.",
                "Un confronto (y == 1) genera una maschera booleana che filtra subito le righe senza cicli! Con np.where, np.maximum e np.linalg poche righe implementano interi algoritmi ML."
            ),
            analogy = LText(
                "Placing a stencil with holes over a grid — operations act ONLY through the True openings.",
                "Appoggiare una mascherina traforata sui dati: operi solo dove la maschera è True."
            ),
            formula = "\\text{mask} = (\\mathbf{y} == 1),\\qquad \\text{ReLU}(z) = \\text{np.maximum}(0, z)",
            workedExampleTitle = LText("Group mean & ReLU without loops", "Media per classe e ReLU senza cicli"),
            workedSteps = listOf(
                WorkedStep("pos_mean = X[y == 1].mean(axis=0)", LText("Instantly computes centroid of class 1!", "Calcola all'istante il centroide della classe 1!")),
                WorkedStep("out = np.maximum(0.0, X @ W + b)", LText("Complete dense ReLU layer in 1 line!", "Strato denso con ReLU in 1 sola riga!"))
            ),
            numpy = NumPySnippet(
                "import numpy as np\nz = np.array([-2.0, 0.5, 3.0])\na = np.maximum(0.0, z)\nlabels = np.where(z > 0, 1, 0)\nprint(a, labels)  # [0. 0.5 3.] [0 1 1]",
                LText("np.where acts like a vectorized if-else across arrays!", "np.where funziona come un if-else vettoriale!")
            ),
            mlConnection = LText(
                "K-Means centroid updates, accuracy checks (np.mean(y_pred == y_true)), and neural forward passes all rely on masks and @.",
                "Aggiornamenti K-Means, accuracy e forward pass neurali usano tutti maschere booleane e @."
            ),
            commonMistake = LText(
                "Writing max(0, array) instead of np.maximum(0, array) — Python's built-in max crashes on multi-element arrays!",
                "Usare max(0, array) al posto di np.maximum(0, array) — max() integrato genera errore!"
            ),
            keyTakeaways = listOf(
                LText("Use np.maximum, boolean masks, and @ for zero-loop ML math.", "Usa np.maximum, maschere booleane e @ per evitare cicli lenti.")
            ),
            linkedLab = LabRoute.MATRICES,
            check = KnowledgeCheck(
                question = LText("Which NumPy function applies ReLU element-wise across an array z?", "Quale funzione NumPy applica ReLU elemento per elemento su un array z?"),
                options = listOf(LText("np.maximum(0, z)", "np.maximum(0, z)"), LText("np.max(0, z)", "np.max(0, z)"), LText("z.argmax()", "z.argmax()")),
                correctIndex = 0,
                hint = LText("np.max collapses an array to a scalar; element-wise has a longer name.", "np.max comprime a un singolo numero."),
                explanation = LText("np.maximum(0, z) compares 0 against every entry element-wise cleanly.", "np.maximum(0, z) confronta 0 con ogni elemento dell'array.")
            )
        ),
        Lesson(
            id = "py4_data_pipelines",
            moduleId = "mod_python_numpy",
            chapter = LText("Python Workflows", "Workflow Python"),
            title = LText("Clean Data Prep & Leak-Free Pipelines", "Pulizia Dati e Pipeline Senza Leakage"),
            summary = LText(
                "Build end-to-end NumPy train/val/test preprocessing pipelines that save exact train statistics safely.",
                "Costruisci pipeline di preprocessing train/val/test senza alcuna contaminazione di dati."
            ),
            difficulty = Difficulty.INTERMEDIATE,
            durationMinutes = 8,
            prerequisites = listOf("py3_numpy_linalg", "ml_feature_scaling"),
            objectives = listOf(
                LText("Store training mean/std once and reuse them on validation and unseen production inputs.", "Salvare media/std del training e riapplicarle su test e produzione."),
                LText("Debug NaNs, Inf values, and shape assertions proactively.", "Individuare subito NaN, Inf e shape errate.")
            ),
            intuition = LText(
                "Your production model sees ONE new customer at a time — it cannot recompute mean/std on a single row! So your training pipeline MUST remember train_mean and train_std forever, and assert finite shapes before fitting weights.",
                "In produzione arriva una riga alla volta: non puoi ricalcolare la media su una riga sola! La pipeline salva train_mean e train_std del training e controlla NaN/Inf prima dell'addestramento."
            ),
            analogy = LText(
                "Baking scale tare: calibrate the scale once on an empty bowl (fit on train), then weigh new ingredients using that same tare (transform on val/test).",
                "Tarare la bilancia una volta sola all'inizio e riapplicare sempre la stessa tara."
            ),
            formula = "X_{\\text{test,scaled}} = \\frac{X_{\\text{test}} - \\mu_{\\text{train}}}{\\sigma_{\\text{train}} + 10^{-8}}",
            workedExampleTitle = LText("Guard against zero-variance constant features", "Protezione su feature costanti a varianza zero"),
            workedSteps = listOf(
                WorkedStep("If a column is always 5.0, std = 0.0 → division produces NaN!", LText("Adding + 1e-8 or np.where(std==0, 1, std) stops crash.", "Aggiungere + 1e-8 evita divisioni per zero e NaN!")),
                WorkedStep("Assert np.all(np.isfinite(X_scaled))", LText("Fast safety check before training.", "Controllo rapido prima del training."))
            ),
            numpy = NumPySnippet(
                "mu = X_train.mean(axis=0)\nsigma = np.where(X_train.std(axis=0) == 0, 1.0, X_train.std(axis=0))\nX_tr = (X_train - mu) / sigma\nX_te = (X_test - mu) / sigma  # reuse mu, sigma!",
                LText("Notice X_test uses mu and sigma from X_train — zero leakage!", "X_test usa mu e sigma di X_train — zero data leakage!")
            ),
            mlConnection = LText(
                "In ML Forge's Project Studio, you can toggle normalization and split ratios interactively to watch test metrics shift fairly!",
                "Nello Studio Progetti ML puoi provare dal vivo scaling e split train/test osservando le metriche!"
            ),
            commonMistake = LText(
                "Re-computing X_test.mean() on the test split or forgetting + 1e-8 on zero-variance columns.",
                "Ricalcolare mean/std sul test set o dividere per std = 0!"
            ),
            keyTakeaways = listOf(
                LText("Save training statistics; guard against zero std and NaNs.", "Salva le statistiche di training e proteggiti da std = 0 e NaN.")
            ),
            linkedLab = LabRoute.PROJECT_STUDIO
        )
    )
)
