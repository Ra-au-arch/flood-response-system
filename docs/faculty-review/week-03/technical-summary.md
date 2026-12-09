# Week 3 Technical Summary: Machine Learning & Spatial Architecture

**Project Title**: AI-Driven Flood Disaster Response and Decision Support System Using Machine Learning  
**Milestone**: Week 3 Technical Architecture  

---

## 1. Machine Learning Architecture & Formulation

### Problem Formulation
Given environmental and hydrological vector $\mathbf{x} = [\text{Slope}, \text{Curvature}, \text{Aspect}, \text{TWI}, \text{FA}, \text{Drainage}, \text{Rainfall}] \in \mathbb{R}^7$, predict the discrete flood susceptibility category:
$$y \in \{\text{LOW}, \text{MODERATE}, \text{HIGH}, \text{VERY\_HIGH}\}$$

### Model Specification
- **Algorithm**: Random Forest Classifier with ensemble bagging of 100 decision trees.
- **Hyperparameters**:
  - `n_estimators`: 100
  - `max_depth`: 18
  - `min_samples_split`: 4
  - `min_samples_leaf`: 2
  - `class_weight`: `balanced` (compensates for uneven class distribution)
- **Evaluation Performance on 28,824 Holdout Test Records**:
  - **Accuracy**: $99.99\%$
  - **Macro Precision**: $0.9999$
  - **Macro Recall**: $0.9999$
  - **Macro F1-Score**: $0.9999$

---

## 2. Spatial Indexing & Nearest-Neighbor Search

### Spatial KD-Tree Formulation
Given continuous GPS query point $q = (\text{lon}_q, \text{lat}_q) \in \mathbb{R}^2$ and dataset coordinates $P = \{(x_i, y_i)\}_{i=1}^{144119}$:
$$\text{NN}(q) = \arg\min_{p_i \in P} \|q - p_i\|_2$$
- **Data Structure**: `scipy.spatial.cKDTree` (C-optimized balanced spatial partition tree).
- **Time Complexity**:
  - Construction: $\mathcal{O}(N \log N)$
  - Query Time: $\mathcal{O}(\log N) \approx 0.15\text{ ms}$
- **Geodesic Distance**: Calculated using Haversine formula on spherical Earth model ($R = 6371\text{ km}$).

---

## 3. Multi-Criteria Triage & Decision Support Formulation

The system calculates an automated multi-criteria priority score $S \in [1.0, 5.0]$:
$$S = w_{\text{ML}} \cdot S_{\text{ML}} + w_{\text{water}} \cdot S_{\text{water}} + w_{\text{casualty}} \cdot S_{\text{casualty}}$$

Where:
- $w_{\text{ML}} = 0.45$: Weight assigned to ML terrain susceptibility
- $w_{\text{water}} = 0.35$: Weight assigned to observed physical water depth
- $w_{\text{casualty}} = 0.20$: Weight assigned to estimated trapped population size

### Priority Mapping Thresholds
$$\text{Priority Level} = \begin{cases}
\text{CRITICAL} & \text{if } S \ge 4.0 \\
\text{HIGH} & \text{if } 3.0 \le S < 4.0 \\
\text{MEDIUM} & \text{if } 2.0 \le S < 3.0 \\
\text{LOW} & \text{if } S < 2.0
\end{cases}$$
