import { useTranslation } from "react-i18next";
import { Plus, Trash2 } from "lucide-react";

import { Button } from "~/components/ui/button";
import { Input } from "~/components/ui/input";
import {
    Card,
    CardContent,
    CardHeader,
    CardTitle,
} from "~/components/ui/card";

type LuggageType = "cabina" | "bodega";

export type LuggageDraft = {
    id: string;
    type: LuggageType;
    weight: string;
    length: string;
    width: string;
    height: string;
};

export type LuggageRequest = {
    type: LuggageType;
    weight: number;
    length: number;
    width: number;
    height: number;
};

type Props = {
    value: LuggageDraft[];
    onChange: (value: LuggageDraft[]) => void;
};

// Only tells the bags of the form apart. crypto.randomUUID() is missing over plain HTTP.
let lastDraftId = 0;

function newLuggage(): LuggageDraft {
    return {
        id: String(++lastDraftId),
        type: "cabina",
        weight: "",
        length: "",
        width: "",
        height: "",
    };
}

export function toLuggageRequests(
    drafts: LuggageDraft[]
): LuggageRequest[] | null {

    const requests: LuggageRequest[] = [];

    for (const draft of drafts) {

        const weight = Number(draft.weight);
        const length = Number(draft.length);
        const width = Number(draft.width);
        const height = Number(draft.height);

        const measurements = [
            weight, length, width, height
        ];

        if (
            !measurements.every(
                (n) => Number.isFinite(n) && n > 0
            )
        ) {
            return null;
        }

        const valid =
            draft.type === "cabina"
                ? weight <= 10
                && length <= 55
                && width <= 35
                && height <= 25
                : draft.type === "bodega"
                && weight <= 23
                && length + width + height <= 158;

        if (!valid) {
            return null;
        }

        requests.push({
            type: draft.type,
            weight,
            length,
            width,
            height,
        });
    }

    return requests;
}

export function LuggageFields({
                                  value,
                                  onChange,
                              }: Props) {

    const { t } = useTranslation();

    function update(
        id: string,
        changes: Partial<LuggageDraft>
    ) {
        onChange(
            value.map((item) =>
                item.id === id
                    ? { ...item, ...changes }
                    : item
            )
        );
    }

    function remove(id: string) {
        onChange(
            value.filter((item) => item.id !== id)
        );
    }

    const fields = [
        { key: "weight", label: t("luggage.weight") },
        { key: "length", label: t("luggage.length") },
        { key: "width", label: t("luggage.width") },
        { key: "height", label: t("luggage.height") },
    ] as const;

    return (
        <section className="flex flex-col gap-4">

            <h2 className="font-heading text-2xl font-bold">
                {t("luggage.title")}
            </h2>

            {value.map((item, index) => {

                const valid =
                    toLuggageRequests([item]) !== null;

                const completed = fields.every(
                    ({ key }) => item[key].trim() !== ""
                );

                return (
                    <Card key={item.id}>

                        <CardHeader>
                            <div className="flex items-center justify-between">
                                <CardTitle>
                                    {t("luggage.item")} {index + 1}
                                </CardTitle>

                                <Button
                                    type="button"
                                    variant="outline"
                                    size="sm"
                                    onClick={() => remove(item.id)}
                                >
                                    <Trash2 />
                                    {t("luggage.remove")}
                                </Button>
                            </div>
                        </CardHeader>

                        <CardContent className="flex flex-col gap-4">

                            <label className="flex flex-col gap-2">
                                {t("luggage.type")}

                                <select
                                    value={item.type}
                                    onChange={(event) =>
                                        update(item.id, {
                                            type: event.target.value as LuggageType,
                                        })
                                    }
                                    className="h-10 rounded-xl border-2
                             border-input bg-card px-3"
                                >
                                    <option value="cabina">
                                        {t("luggage.cabin")}
                                    </option>

                                    <option value="bodega">
                                        {t("luggage.hold")}
                                    </option>
                                </select>
                            </label>

                            <p className="text-sm text-muted-foreground">
                                {item.type === "cabina"
                                    ? t("luggage.cabinLimits")
                                    : t("luggage.holdLimits")}
                            </p>

                            <div className="grid grid-cols-2 gap-4">

                                {fields.map(({ key, label }) => (
                                    <label
                                        key={key}
                                        className="flex flex-col gap-2"
                                    >
                                        {label}

                                        <Input
                                            type="number"
                                            min="0.01"
                                            step="any"
                                            required
                                            value={item[key]}
                                            onChange={(event) =>
                                                update(item.id, {
                                                    [key]: event.target.value,
                                                })
                                            }
                                        />
                                    </label>
                                ))}

                            </div>

                            {completed && (
                                <p
                                    aria-live="polite"
                                    className={
                                        valid
                                            ? "text-sm text-foreground"
                                            : "text-sm text-destructive"
                                    }
                                >
                                    {valid
                                        ? t("luggage.valid")
                                        : t("luggage.invalid")}
                                </p>
                            )}

                        </CardContent>
                    </Card>
                );
            })}

            <Button
                type="button"
                variant="outline"
                onClick={() =>
                    onChange([...value, newLuggage()])
                }
            >
                <Plus />
                {t("luggage.add")}
            </Button>

        </section>
    );
}