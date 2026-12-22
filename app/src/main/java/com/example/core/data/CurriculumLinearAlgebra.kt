package com.example.core.data

import com.example.core.localization.LText

val linearAlgebraModule = CurriculumModule(
    id = "mod_linear_algebra",
    stageNumber = 2,
    title = LText("Linear Algebra", "Algebra Lineare"),
    subtitle = LText(
        "Vectors, dot products, distances, projections, matrices, transforms & eigenvalues",
        "Vettori, prodotto scalare, distanze, proiezioni, matrici, trasformazioni e autovalori"
    ),
    difficulty = Difficulty.BEGINNER,
    lessons = listOf(
        Lesson(
            id = "la1_vectors",
            moduleId = "mod_linear_algebra",
            chapter = LText("Chapter A · Scalars & Vectors", "Capitolo A · Scalari e Vettori"),
            title = LText("Scalars, Vectors & Operations", "Scalari, Vettori e Operazioni"),
            summary = LText(
                "Learn what vectors really are: ordered lists of numbers you can draw as arrows.",
                "Scopri cosa sono davvero i vettori: liste ordinate di numeri disegnabili come frecce."
            ),
            difficulty = Difficulty.BEGINNER,
            durationMinutes = 10,
            prerequisites = listOf("f2_lines"),
            objectives = listOf(
                LText("Distinguish scalars from 2D/3D vectors.", "Distinguere scalari da vettori 2D/3D."),
                LText("Add, subtract, scale, and compute vector magnitude.", "Sommare, sottrarre, scalare e calcolare la lunghezza di un vettore.")
            ),
            intuition = LText(
                "A single number like 24°C is a scalar. When you need more than one number together — like [area, rooms] = [85, 3] for a house, or an arrow moving 3 steps east and 2 steps north — you group them into a vector.",
                "Un singolo numero come 24°C è uno scalare. Quando ti servono più numeri insieme — come [superficie, stanze] = [85, 3] per una casa, o una freccia che va 3 passi a est e 2 a nord — li raggruppi in un vettore."
            ),
            analogy = LText(
                "Think of a treasure map instruction: 'Walk 3 blocks right and 4 blocks up.' Adding two vectors means following the first arrow, then starting the second arrow right at its tip!",
                "Pensa a una mappa del tesoro: 'Cammina 3 isolati a destra e 4 in su.' Sommare due vettori significa seguire la prima freccia e poi partire con la seconda dalla sua punta!"
            ),
            formula = "\\vec{v} = \\begin{bmatrix} x \\\\ y \\end{bmatrix} \\quad \\vec{u}+\\vec{v} = \\begin{bmatrix} u_x+v_x \\\\ u_y+v_y \\end{bmatrix} \\quad \\|\\vec{v}\\| = \\sqrt{x^2 + y^2}",
            symbols = listOf(
                SymbolMeaning("u, v", LText("Vectors (lists of numbers / arrows).", "Vettori (liste di numeri / frecce).")),
                SymbolMeaning("c · v", LText("Scalar multiplication: stretches or flips arrow v.", "Moltiplicazione scalare: allunga, accorcia o inverte v.")),
                SymbolMeaning("‖v‖", LText("Magnitude (length) calculated via Pythagoras.", "Modulo (lunghezza) calcolato con Pitagora."))
            ),
            workedExampleTitle = LText("u = [3, 1], v = [1, 3] → compute u + v and ‖u‖", "u = [3, 1], v = [1, 3] → calcola u + v e ‖u‖"),
            workedSteps = listOf(
                WorkedStep("u + v = [3 + 1, 1 + 3] = [4, 4]", LText("Add matching coordinates component by component.", "Somma le coordinate corrispondenti una per una.")),
                WorkedStep("u - v = [3 - 1, 1 - 3] = [2, -2]", LText("Points from the tip of v to the tip of u.", "Punta dalla freccia v verso la freccia u.")),
                WorkedStep("‖u‖ = √(3² + 1²) = √10 ≈ 3.16", LText("Apply Pythagorean theorem to components.", "Applica il teorema di Pitagora alle componenti."))
            ),
            numpy = NumPySnippet(
                code = "import numpy as np\nu = np.array([3, 1])\nv = np.array([1, 3])\nprint(u + v)            # [4 4]\nprint(np.linalg.norm(u)) # 3.162...",
                explanation = LText(
                    "Notice Python lists concatenate with +, whereas NumPy arrays perform real mathematical vector addition!",
                    "Nota: le liste Python si concatenano con +, mentre gli array NumPy fanno vera somma vettoriale!"
                )
            ),
            mlConnection = LText(
                "Every single data sample (an image, a house, a user profile) is represented inside a computer as a feature vector.",
                "Ogni singolo dato (un'immagine, una casa, un profilo) viene rappresentato nel computer come un vettore di feature."
            ),
            commonMistake = LText(
                "You can only add or subtract vectors of the exact same dimension (e.g., 2D with 2D).",
                "Puoi sommare o sottrarre solo vettori con la stessa identica dimensione (es. 2D con 2D)."
            ),
            keyTakeaways = listOf(
                LText("Vectors combine direction and size — or store multiple features.", "I vettori combinano direzione e lunghezza, oppure raggruppano più feature."),
                LText("Normalizing divides v by ‖v‖ to give length 1.", "Normalizzare divide v per ‖v‖ per ottenere lunghezza 1.")
            ),
            linkedLab = LabRoute.VECTORS,
            glossaryIds = listOf("scalar", "vector"),
            check = KnowledgeCheck(
                question = LText("What is the magnitude ‖v‖ of v = [3, 4]?", "Quanto vale il modulo ‖v‖ di v = [3, 4]?"),
                options = listOf(LText("5", "5"), LText("7", "7"), LText("12", "12"), LText("25", "25")),
                correctIndex = 0,
                hint = LText("Square each number, add them, then take the square root.", "Eleva al quadrato, somma, poi fai la radice quadrata."),
                explanation = LText("√(3² + 4²) = √(9 + 16) = √25 = 5.", "√(3² + 4²) = √(9 + 16) = √25 = 5.")
            )
        ),
        Lesson(
            id = "la2_dot_product",
            moduleId = "mod_linear_algebra",
            chapter = LText("Chapter B · Dot Products", "Capitolo B · Prodotto Scalare"),
            title = LText("Dot Products & Alignment", "Prodotto Scalare e Allineamento"),
            summary = LText(
                "Discover the single operation that measures similarity — and powers every neuron.",
                "Scopri l'operazione che misura la similarità e alimenta ogni singolo neurone."
            ),
            difficulty = Difficulty.BEGINNER,
            durationMinutes = 9,
            prerequisites = listOf("la1_vectors"),
            objectives = listOf(
                LText("Compute the dot product of two vectors.", "Calcolare il prodotto scalare di due vettori."),
                LText("Interpret positive, zero, and negative dot products geometrically.", "Interpretare geometricamente risultati positivi, zero e negativi.")
            ),
            intuition = LText(
                "The dot product asks a super useful question: 'How much do these two vectors point in the same direction?' It multiplies matching numbers and adds them all up into one single scalar.",
                "Il prodotto scalare fa una domanda utilissima: 'Quanto puntano nella stessa direzione questi due vettori?' Moltiplica le coppie corrispondenti e somma tutto in un solo numero."
            ),
            analogy = LText(
                "Imagine pushing a box along a track. If you push forward along the track, dot product is large positive. If you push sideways (90°), you do zero useful work (dot product = 0). Pushing backward gives a negative dot product!",
                "Immagina di spingere una scatola lungo un binario. Spingendo in avanti il prodotto è positivo. Di lato (90°) il lavoro utile è zero. Spingendo indietro è negativo!"
            ),
            formula = "\\vec{u} \\cdot \\vec{v} = u_x v_x + u_y v_y = \\|\\vec{u}\\|\\,\\|\\vec{v}\\|\\cos(\\theta)",
            symbols = listOf(
                SymbolMeaning("u · v", LText("Single number measuring alignment.", "Un solo numero che misura l'allineamento.")),
                SymbolMeaning("θ", LText("The angle between arrows u and v.", "L'angolo tra le frecce u e v.")),
                SymbolMeaning("cos(θ)", LText("1 when aligned, 0 at 90°, -1 when opposite.", "1 se allineati, 0 a 90°, -1 se opposti."))
            ),
            workedExampleTitle = LText("Test whether u = [2, 4] and v = [-2, 1] are perpendicular", "Verifica se u = [2, 4] e v = [-2, 1] sono perpendicolari"),
            workedSteps = listOf(
                WorkedStep("u · v = (2)(-2) + (4)(1)", LText("Multiply matching coordinates.", "Moltiplica le coordinate corrispondenti.")),
                WorkedStep("= -4 + 4 = 0", LText("Add them together: result is exactly zero!", "Sommale: il risultato è esattamente zero!")),
                WorkedStep("θ = 90° (orthogonal)", LText("Whenever dot product is 0 (non-zero vectors), they form a right angle.", "Quando il prodotto scalare è 0, i vettori formano un angolo retto."))
            ),
            numpy = NumPySnippet(
                code = "import numpy as np\nu = np.array([2, 4])\nv = np.array([-2, 1])\nprint(np.dot(u, v))  # 0\nprint(u @ v)         # 0 (modern operator)",
                explanation = LText(
                    "In modern NumPy/Python, the @ symbol means dot product / matrix multiplication.",
                    "In NumPy moderno, il simbolo @ indica prodotto scalare o moltiplicazione tra matrici."
                )
            ),
            mlConnection = LText(
                "Inside an artificial neuron, computing w · x + b takes a dot product between the input features x and the neuron's learned weights w!",
                "Dentro un neurone artificiale, calcolare w · x + b è esattamente un prodotto scalare tra input x e pesi w!"
            ),
            commonMistake = LText(
                "The dot product of two vectors is a single SCALAR number, NOT another vector.",
                "Il prodotto scalare tra due vettori è un singolo SCALARE, NON un altro vettore."
            ),
            keyTakeaways = listOf(
                LText("u · v > 0 same side, = 0 perpendicular (orthogonal), < 0 opposite side.", "u · v > 0 stessa direzione, = 0 perpendicolari, < 0 opposti."),
                LText("Cosine similarity uses dot product divided by lengths.", "La cosine similarity divide il prodotto scalare per le lunghezze.")
            ),
            linkedLab = LabRoute.VECTORS,
            glossaryIds = listOf("dot_product", "orthogonal"),
            check = KnowledgeCheck(
                question = LText("If u · v = 0 (and neither vector is zero), what is the angle between them?", "Se u · v = 0 (con vettori non nulli), qual è l'angolo tra loro?"),
                options = listOf(LText("90° (perpendicular)", "90° (perpendicolari)"), LText("0° (same direction)", "0° (stessa direzione)"), LText("180° (opposite)", "180° (opposti)")),
                correctIndex = 0,
                hint = LText("cos(θ) = 0 happens at a right angle.", "cos(θ) = 0 accade all'angolo retto."),
                explanation = LText("Perpendicular (orthogonal) vectors have zero projection onto one another, so their dot product is 0.", "I vettori ortogonali non si sovrappongono in direzione, quindi il prodotto scalare è 0.")
            )
        ),
        Lesson(
            id = "la3_norms_proj",
            moduleId = "mod_linear_algebra",
            chapter = LText("Chapters C–D · Distances & Projections", "Capitoli C–D · Distanze e Proiezioni"),
            title = LText("Distances & Vector Projections", "Distanze e Proiezioni Vettoriali"),
            summary = LText(
                "Compare Euclidean vs Manhattan distance and visualize vector shadows.",
                "Confronta distanza Euclidea e Manhattan e visualizza le ombre vettoriali."
            ),
            difficulty = Difficulty.INTERMEDIATE,
            durationMinutes = 8,
            prerequisites = listOf("la2_dot_product"),
            objectives = listOf(
                LText("Compute Euclidean (L2) and Manhattan (L1) distances.", "Calcolare distanza Euclidea (L2) e Manhattan (L1)."),
                LText("Understand projecting vector u onto vector v.", "Comprendere la proiezione del vettore u su v.")
            ),
            intuition = LText(
                "Euclidean distance is 'as the crow flies' in a straight line. Manhattan distance is walking strictly along city blocks (horizontal + vertical). Projection shines a flashlight perpendicular to vector v and measures the shadow cast by u.",
                "La distanza Euclidea è 'in linea d'aria'. Quella Manhattan è camminare lungo gli isolati (orizzontale + verticale). La proiezione illumina perpendicolarmente il vettore v e misura l'ombra di u."
            ),
            analogy = LText(
                "A noon sun directly above a tilted pole casts a shadow straight down onto the ground — that shadow is the projection, and the drop line is the orthogonal component.",
                "Il sole a mezzogiorno sopra un palo inclinato proietta un'ombra a terra: quell'ombra è la proiezione, e la linea verticale è la componente ortogonale."
            ),
            formula = "d_2 = \\sqrt{(x_2-x_1)^2+(y_2-y_1)^2} \\qquad \\text{proj}_{\\vec{v}}(\\vec{u}) = \\frac{\\vec{u}\\cdot\\vec{v}}{\\vec{v}\\cdot\\vec{v}}\\vec{v}",
            symbols = listOf(
                SymbolMeaning("d₁, d₂", LText("Manhattan (L1) and Euclidean (L2) distances.", "Distanze Manhattan (L1) ed Euclidea (L2).")),
                SymbolMeaning("projᵥ(u)", LText("The part of u lying strictly along v.", "La parte di u che giace esattamente lungo v."))
            ),
            workedExampleTitle = LText("Project u = [3, 4] onto v = [4, 0]", "Proietta u = [3, 4] su v = [4, 0]"),
            workedSteps = listOf(
                WorkedStep("u · v = 3(4) + 4(0) = 12", LText("Compute dot product first.", "Calcola prima il prodotto scalare.")),
                WorkedStep("v · v = 4² + 0² = 16", LText("Squared length of target vector v.", "Lunghezza al quadrato del vettore target v.")),
                WorkedStep("proj = (12/16) · [4, 0] = [3, 0]", LText("The shadow lies at [3, 0]; remainder is [0, 4].", "L'ombra cade in [3, 0]; il resto ortogonale è [0, 4]."))
            ),
            numpy = NumPySnippet(
                code = "import numpy as np\nu, v = np.array([3, 4]), np.array([4, 0])\nproj = (np.dot(u, v) / np.dot(v, v)) * v\nprint(proj)  # [3. 0.]",
                explanation = LText("Two dot products and one division give the exact projection vector.", "Due prodotti scalari e una divisione restituiscono la proiezione esatta.")
            ),
            mlConnection = LText(
                "KNN and K-Means rely on distance metrics to group similar data points. PCA uses projections to squash high-dimensional data onto its most informative directions.",
                "KNN e K-Means usano le distanze per raggruppare dati simili. La PCA usa le proiezioni per comprimere dati multidimensionali."
            ),
            commonMistake = LText(
                "If one feature is in meters (0–2) and another in euros (0–500000), distance is dominated by euros! Always scale features first.",
                "Se una feature è in metri (0–2) e l'altra in euro (0–500000), la distanza è dominata dagli euro! Scala sempre le feature prima."
            ),
            keyTakeaways = listOf(
                LText("L2 is straight-line distance; L1 sums absolute coordinate differences.", "L2 è in linea d'aria; L1 somma le differenze assolute."),
                LText("u = projᵥ(u) + orthogonal remainder.", "u = proiezione + componente ortogonale.")
            ),
            linkedLab = LabRoute.VECTORS,
            glossaryIds = listOf("dot_product", "knn"),
            check = KnowledgeCheck(
                question = LText("What is the Manhattan distance between (1, 2) and (4, 6)?", "Qual è la distanza Manhattan tra (1, 2) e (4, 6)?"),
                options = listOf(LText("7", "7"), LText("5", "5"), LText("25", "25"), LText("12", "12")),
                correctIndex = 0,
                hint = LText("Add |4-1| + |6-2|.", "Somma |4-1| + |6-2|."),
                explanation = LText("|4-1| + |6-2| = 3 + 4 = 7. (Euclidean straight-line would be 5.)", "|4-1| + |6-2| = 3 + 4 = 7. (La distanza Euclidea sarebbe 5.)")
            )
        ),
        Lesson(
            id = "la4_matrices",
            moduleId = "mod_linear_algebra",
            chapter = LText("Chapter E · Matrices", "Capitolo E · Matrici"),
            title = LText("Matrices & Matrix Multiplication", "Matrici e Moltiplicazione"),
            summary = LText(
                "Organize tables of data & weights — and master why inner dimensions must match.",
                "Organizza tabelle di dati e pesi — e capisci perché le dimensioni interne devono combaciare."
            ),
            difficulty = Difficulty.INTERMEDIATE,
            durationMinutes = 11,
            prerequisites = listOf("la2_dot_product"),
            objectives = listOf(
                LText("Read matrix shapes (rows × columns) and transpose.", "Leggere dimensioni (righe × colonne) e trasposizione."),
                LText("Multiply matrices correctly using row-by-column dot products.", "Moltiplicare matrici usando prodotti scalari riga × colonna.")
            ),
            intuition = LText(
                "A matrix is simply a neat grid of numbers arranged in rows and columns. Multiplying matrix A by matrix B computes a dot product for every pair of a row from A and a column from B.",
                "Una matrice è semplicemente una griglia ordinata di numeri in righe e colonne. Moltiplicare A per B calcola un prodotto scalare per ogni coppia tra una riga di A e una colonna di B."
            ),
            analogy = LText(
                "Imagine a shop table: rows are orders (apples, pears) and columns are quantities. Multiply by a column of prices, and each row produces the total bill for that order!",
                "Immagina una tabella di ordini (righe) con quantità (colonne). Moltiplica per la colonna dei prezzi e ogni riga ti dà il totale dell'ordine!"
            ),
            formula = "(AB)_{ij} = \\sum_{k=1}^{n} A_{ik} B_{kj} \\qquad (m\\times n)(n\\times p) \\to (m\\times p)",
            symbols = listOf(
                SymbolMeaning("m × n", LText("m rows, n columns.", "m righe, n colonne.")),
                SymbolMeaning("Aᵀ", LText("Transpose: flip rows into columns.", "Trasposta: scambia righe con colonne.")),
                SymbolMeaning("I", LText("Identity matrix: 1s on diagonal, leaves vectors unchanged.", "Matrice identità: 1 sulla diagonale, lascia invariati i vettori.")),
                SymbolMeaning("A⁻¹", LText("Inverse: undoes A if det(A) ≠ 0.", "Inversa: annulla A se det(A) ≠ 0."))
            ),
            workedExampleTitle = LText("Multiply 2×2 matrices [[1,2],[3,4]] · [[5,6],[7,8]]", "Moltiplica [[1,2],[3,4]] · [[5,6],[7,8]]"),
            workedSteps = listOf(
                WorkedStep("top-left = 1·5 + 2·7 = 19", LText("Row 1 of A dot Column 1 of B.", "Riga 1 di A per Colonna 1 di B.")),
                WorkedStep("top-right = 1·6 + 2·8 = 22", LText("Row 1 of A dot Column 2 of B.", "Riga 1 di A per Colonna 2 di B.")),
                WorkedStep("bottom = [3·5+4·7, 3·6+4·8] = [43, 50]", LText("Result: [[19, 22], [43, 50]].", "Risultato: [[19, 22], [43, 50]]."))
            ),
            numpy = NumPySnippet(
                code = "import numpy as np\nA = np.array([[1, 2], [3, 4]])\nB = np.array([[5, 6], [7, 8]])\nprint(A @ B)   # [[19 22], [43 50]]\nprint(A.T)     # Transpose",
                explanation = LText(
                    "Use @ for true matrix multiplication; * multiplies element-by-element (a very different operation!).",
                    "Usa @ per la vera moltiplicazione tra matrici; * moltiplica elemento per elemento!"
                )
            ),
            mlConnection = LText(
                "One entire layer of a neural network evaluates hundreds of neurons in parallel with a single matrix multiply: Z = X @ W + b.",
                "Un intero strato di una rete neurale calcola centinaia di neuroni in parallelo con una sola moltiplicazione di matrici: Z = X @ W + b."
            ),
            commonMistake = LText(
                "Order matters! In general, A @ B ≠ B @ A. Always check that A's columns equal B's rows.",
                "L'ordine conta! In generale A @ B ≠ B @ A. Controlla sempre che le colonne di A siano uguali alle righe di B."
            ),
            keyTakeaways = listOf(
                LText("(m×n) @ (n×p) works only if inner numbers match, yielding (m×p).", "(m×n) @ (n×p) funziona solo se i numeri interni coincidono, dando (m×p)."),
                LText("A matrix with determinant 0 squashes space and has no inverse.", "Una matrice con determinante 0 schiaccia lo spazio e non ha inversa.")
            ),
            linkedLab = LabRoute.MATRICES,
            glossaryIds = listOf("matrix", "determinant"),
            check = KnowledgeCheck(
                question = LText("Can you multiply a (2×3) matrix by a (3×4) matrix, and what is the result shape?", "Puoi moltiplicare (2×3) per (3×4) e che forma ha il risultato?"),
                options = listOf(LText("Yes, result is (2×4)", "Sì, risultato (2×4)"), LText("Yes, result is (3×3)", "Sì, risultato (3×3)"), LText("No, incompatible shapes", "No, forme incompatibili")),
                correctIndex = 0,
                hint = LText("Check the two inner numbers (3 and 3) and keep the outer ones.", "Controlla i due numeri interni (3 e 3) e tieni quelli esterni."),
                explanation = LText("Inner dimensions match (3 = 3), so multiplication is valid and yields outer shape (2×4).", "Le dimensioni interne combaciano (3 = 3), quindi il risultato ha forma (2×4).")
            )
        ),
        Lesson(
            id = "la5_transforms_eigen",
            moduleId = "mod_linear_algebra",
            chapter = LText("Chapters F–H · Transforms, Systems & Eigenvalues", "Capitoli F–H · Trasformazioni, Sistemi e Autovalori"),
            title = LText("Linear Transformations & Eigenvalues", "Trasformazioni Lineari e Autovalori"),
            summary = LText(
                "Watch matrices stretch, rotate & shear the grid — and discover arrows that refuse to rotate.",
                "Guarda le matrici scalare, ruotare e inclinare la griglia — e scopri le frecce che non ruotano."
            ),
            difficulty = Difficulty.ADVANCED,
            durationMinutes = 11,
            prerequisites = listOf("la4_matrices"),
            objectives = listOf(
                LText("See columns of a 2×2 matrix as where î and ĵ land.", "Vedere le colonne di una matrice 2×2 come la destinazione di î e ĵ."),
                LText("Understand eigenvectors intuitively as fixed-direction axes.", "Capire gli autovettori intuitivamente come direzioni fisse.")
            ),
            intuition = LText(
                "Every matrix is secretly a geometric machine that moves the entire coordinate grid while keeping grid lines straight and evenly spaced. Most arrows change direction when transformed — eigenvectors are the rare special arrows that stay on their exact same line, only getting stretched or flipped by a factor λ (the eigenvalue).",
                "Ogni matrice è una macchina geometrica che muove l'intera griglia mantenendo le linee dritte e parallele. Quasi tutte le frecce cambiano direzione — gli autovettori sono le rare frecce speciali che restano sulla stessa retta, solo allungate o invertite di un fattore λ (autovalore)."
            ),
            analogy = LText(
                "When you stretch a rubber sheet purely horizontally, vertical lines stay vertical (eigenvalue = 1) and horizontal lines stay horizontal (eigenvalue = stretch factor). Every diagonal line tilts!",
                "Quando stiri un foglio di gomma solo in orizzontale, le linee verticali restano verticali (λ = 1) e quelle orizzontali restano orizzontali (λ = fattore di stiramento)."
            ),
            formula = "A\\vec{v} = \\lambda \\vec{v} \\qquad \\det(A - \\lambda I) = 0",
            symbols = listOf(
                SymbolMeaning("A", LText("Transformation matrix.", "Matrice di trasformazione.")),
                SymbolMeaning("v", LText("Eigenvector (keeps its line direction).", "Autovettore (mantiene la sua direzione).")),
                SymbolMeaning("λ", LText("Eigenvalue (stretch/shrink factor).", "Autovalore (fattore di scala)."))
            ),
            workedExampleTitle = LText("Diagonal scaling A = [[3, 0], [0, 1]]", "Scala diagonale A = [[3, 0], [0, 1]]"),
            workedSteps = listOf(
                WorkedStep("A · [1, 0] = [3, 0] = 3 · [1, 0]", LText("x-axis vector keeps direction, stretched ×3 → λ₁ = 3.", "Il vettore sull'asse x mantiene la direzione, ×3 → λ₁ = 3.")),
                WorkedStep("A · [0, 1] = [0, 1] = 1 · [0, 1]", LText("y-axis vector stays unchanged → λ₂ = 1.", "Il vettore sull'asse y resta invariato → λ₂ = 1."))
            ),
            numpy = NumPySnippet(
                code = "import numpy as np\nA = np.array([[3, 0], [0, 1]])\nvals, vecs = np.linalg.eig(A)\nprint(vals)  # [3. 1.]",
                explanation = LText("np.linalg.eig returns both eigenvalues and unit eigenvectors.", "np.linalg.eig restituisce sia gli autovalori sia gli autovettori unitari.")
            ),
            mlConnection = LText(
                "Principal Component Analysis (PCA) finds the eigenvectors of a dataset's covariance matrix to discover the directions with the most information!",
                "La PCA trova gli autovettori della matrice di covarianza per scoprire le direzioni con più informazione nei dati!"
            ),
            commonMistake = LText(
                "A pure 90° rotation matrix has NO real eigenvectors in 2D, because every single arrow rotates off its original line.",
                "Una rotazione pura di 90° non ha autovettori reali in 2D, perché ogni singola freccia cambia direzione."
            ),
            keyTakeaways = listOf(
                LText("det(A) equals how much area scales under transformation A.", "det(A) indica di quanto cambia l'area sotto la trasformazione A."),
                LText("A · v = λ · v captures stretch without rotation.", "A · v = λ · v descrive uno stiramento senza rotazione.")
            ),
            linkedLab = LabRoute.TRANSFORMS,
            glossaryIds = listOf("eigenvector", "determinant", "pca"),
            check = KnowledgeCheck(
                question = LText("If v is an eigenvector with λ = 2, what does matrix A do to v?", "Se v è un autovettore con λ = 2, cosa fa la matrice A a v?"),
                options = listOf(LText("Doubles its length without changing its line", "Raddoppia la lunghezza mantenendo la stessa direzione"), LText("Rotates it by 90°", "Lo ruota di 90°"), LText("Turns it into [0, 0]", "Lo trasforma in [0, 0]")),
                correctIndex = 0,
                hint = LText("Plug λ = 2 into A · v = λ · v.", "Inserisci λ = 2 in A · v = λ · v."),
                explanation = LText("A · v = 2v simply scales v to twice its length along the same direction.", "A · v = 2v raddoppia semplicemente la lunghezza lungo la stessa retta.")
            )
        )
    )
)
