package com.traneptora.jxlatte.color;

import java.io.IOException;
import java.util.Objects;

import com.traneptora.jxlatte.io.Bitreader;
import com.traneptora.jxlatte.io.InvalidBitstreamException;

public class ToneMapping {
    public final float intensityTarget;
    public final float minNits;
    public final boolean relativeToMaxDisplay;
    public final float linearBelow;

    public ToneMapping() {
        intensityTarget = 255f;
        minNits = 0f;
        relativeToMaxDisplay = false;
        linearBelow = 0f;
    }

    public ToneMapping(Bitreader reader) throws IOException {
        if (reader.readBool()) {
            intensityTarget = 255f;
            minNits = 0f;
            relativeToMaxDisplay = false;
            linearBelow = 0f;
        } else {
            intensityTarget = reader.readF16();
            if (intensityTarget <= 0f)
                throw new InvalidBitstreamException("Intensity Target must be positive");
            minNits = reader.readF16();
            if (minNits < 0f)
                throw new InvalidBitstreamException("Min Nits must be positive");
            if (minNits > intensityTarget)
                throw new InvalidBitstreamException("Min Nits must be at most the Intensity Target");
            relativeToMaxDisplay = reader.readBool();
            linearBelow = reader.readF16();
            if (relativeToMaxDisplay && (linearBelow < 0f || linearBelow > 1f))
                throw new InvalidBitstreamException("Linear Below out of relative range");
            if (!relativeToMaxDisplay && linearBelow < 0f)
                throw new InvalidBitstreamException("Linear Below must be nonnegative");
        }
    }

    @Override
    public int hashCode() {
        return Objects.hash(Float.valueOf(intensityTarget), Float.valueOf(minNits),
                Boolean.valueOf(relativeToMaxDisplay), Float.valueOf(linearBelow));
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        ToneMapping other = (ToneMapping) obj;
        return Float.floatToIntBits(intensityTarget) == Float.floatToIntBits(other.intensityTarget)
                && Float.floatToIntBits(minNits) == Float.floatToIntBits(other.minNits)
                && relativeToMaxDisplay == other.relativeToMaxDisplay
                && Float.floatToIntBits(linearBelow) == Float.floatToIntBits(other.linearBelow);
    }

    @Override
    public String toString() {
        return String.format("ToneMapping [intensityTarget=%s, minNits=%s, relativeToMaxDisplay=%s, linearBelow=%s]",
                intensityTarget, minNits, relativeToMaxDisplay, linearBelow);
    }
}
